package com.campus.runner.service.impl;

import com.campus.runner.common.BizException;
import com.campus.runner.common.PageResult;
import com.campus.runner.common.ResultCode;
import com.campus.runner.dto.ContactMessageCreateRequest;
import com.campus.runner.dto.ContactReplyRequest;
import com.campus.runner.entity.ContactMessage;
import com.campus.runner.entity.OrderTask;
import com.campus.runner.entity.SysUser;
import com.campus.runner.mapper.ContactMessageMapper;
import com.campus.runner.mapper.OrderTaskMapper;
import com.campus.runner.mapper.SysUserMapper;
import com.campus.runner.service.ContactMessageService;
import com.campus.runner.vo.ContactMessageVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * 发布方/接单方联系管理员的消息业务实现。
 */
@Service
@RequiredArgsConstructor
public class ContactMessageServiceImpl implements ContactMessageService {

    private static final int MAX_CONTENT_LENGTH = 500;
    private static final int MAX_PAGE_SIZE = 100;
    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_REPLIED = "REPLIED";
    private static final Set<String> ADMIN_FILTER_STATUSES = Set.of(STATUS_PENDING, STATUS_REPLIED);
    private static final int STATUS_NORMAL = 1;

    private final ContactMessageMapper contactMessageMapper;
    private final OrderTaskMapper orderTaskMapper;
    private final SysUserMapper sysUserMapper;

    @Override
    @Transactional
    public ContactMessageVO createMessage(Long userId, ContactMessageCreateRequest request) {
        if (request == null) {
            throw new BizException(ResultCode.BAD_REQUEST, "请求参数不能为空");
        }
        String content = trimToNull(request.getContent());
        if (content == null) {
            throw new BizException(ResultCode.BAD_REQUEST, "留言内容不能为空");
        }
        validateLength(content, MAX_CONTENT_LENGTH, "留言内容");
        SysUser user = requireActiveUser(userId);

        Long orderId = request.getOrderId();
        OrderTask order = null;
        if (orderId != null) {
            order = orderTaskMapper.selectById(orderId);
            if (order == null) {
                throw new BizException(ResultCode.NOT_FOUND, "订单不存在");
            }
            boolean publisher = userId.equals(order.getPublisherId());
            boolean runner = order.getRunnerId() != null && userId.equals(order.getRunnerId());
            if (!publisher && !runner) {
                throw new BizException(ResultCode.FORBIDDEN, "只能就自己参与的订单联系管理员");
            }
        }

        ContactMessage message = new ContactMessage();
        message.setUserId(userId);
        message.setOrderId(orderId);
        message.setContent(content);
        message.setStatus(STATUS_PENDING);
        contactMessageMapper.insert(message);
        return toVO(contactMessageMapper.selectById(message.getId()), user, order);
    }

    @Override
    public List<ContactMessageVO> listMyMessages(Long userId, Long orderId) {
        SysUser user = requireActiveUser(userId);
        return contactMessageMapper.selectByUser(userId, orderId).stream()
                .map(message -> toVO(message, user, message.getOrderId() == null
                        ? null : orderTaskMapper.selectById(message.getOrderId())))
                .toList();
    }

    @Override
    public PageResult<ContactMessageVO> listAdminMessages(String status, int pageNum, int pageSize) {
        int offset = resolveOffset(pageNum, pageSize);
        String statusFilter = normalizeStatusFilter(status);
        long total = contactMessageMapper.countAdminList(statusFilter);
        List<ContactMessage> messages = total == 0
                ? List.of()
                : contactMessageMapper.selectAdminList(statusFilter, offset, pageSize);
        return new PageResult<>(total,
                messages.stream().map(message -> toVO(message,
                        sysUserMapper.selectById(message.getUserId()),
                        message.getOrderId() == null ? null : orderTaskMapper.selectById(message.getOrderId())))
                        .toList(),
                pageNum, pageSize);
    }

    @Override
    @Transactional
    public ContactMessageVO reply(Long adminId, Long messageId, ContactReplyRequest request) {
        if (messageId == null) {
            throw new BizException(ResultCode.BAD_REQUEST, "消息 ID 不能为空");
        }
        if (request == null) {
            throw new BizException(ResultCode.BAD_REQUEST, "请求参数不能为空");
        }
        String reply = trimToNull(request.getReply());
        if (reply == null) {
            throw new BizException(ResultCode.BAD_REQUEST, "回复内容不能为空");
        }
        validateLength(reply, MAX_CONTENT_LENGTH, "回复内容");
        ContactMessage message = contactMessageMapper.selectById(messageId);
        if (message == null) {
            throw new BizException(ResultCode.NOT_FOUND, "联系消息不存在");
        }
        requireActiveUser(adminId);
        if (contactMessageMapper.reply(messageId, reply, adminId) == 0) {
            throw new BizException(ResultCode.NOT_FOUND, "联系消息不存在");
        }
        return toVO(contactMessageMapper.selectById(messageId),
                sysUserMapper.selectById(message.getUserId()),
                message.getOrderId() == null ? null : orderTaskMapper.selectById(message.getOrderId()));
    }

    private ContactMessageVO toVO(ContactMessage message, SysUser user, OrderTask order) {
        ContactMessageVO vo = new ContactMessageVO();
        vo.setId(message.getId());
        vo.setUserId(message.getUserId());
        if (user != null) {
            vo.setUsername(user.getUsername());
            vo.setNickname(user.getNickname());
            vo.setUserRole(user.getRole());
        }
        vo.setOrderId(message.getOrderId());
        if (order != null) {
            vo.setOrderNo(order.getOrderNo());
        }
        vo.setContent(message.getContent());
        vo.setReply(message.getReply());
        vo.setStatus(message.getStatus());
        vo.setRepliedBy(message.getRepliedBy());
        if (message.getRepliedBy() != null) {
            SysUser admin = sysUserMapper.selectById(message.getRepliedBy());
            if (admin != null) {
                vo.setRepliedByName(admin.getNickname());
            }
        }
        vo.setRepliedAt(message.getRepliedAt());
        vo.setCreateTime(message.getCreateTime());
        return vo;
    }

    private SysUser requireActiveUser(Long userId) {
        SysUser user = userId == null ? null : sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ResultCode.UNAUTHORIZED, "账号不存在，请重新登录");
        }
        if (!Integer.valueOf(STATUS_NORMAL).equals(user.getStatus())) {
            throw new BizException(ResultCode.FORBIDDEN, "账号已被禁用");
        }
        return user;
    }

    private String normalizeStatusFilter(String status) {
        if (!StringUtils.hasText(status)) {
            return null;
        }
        String normalized = status.trim().toUpperCase(Locale.ROOT);
        if (!ADMIN_FILTER_STATUSES.contains(normalized)) {
            throw new BizException(ResultCode.BAD_REQUEST, "status 仅支持 PENDING 或 REPLIED");
        }
        return normalized;
    }

    private int resolveOffset(int pageNum, int pageSize) {
        if (pageNum < 1) {
            throw new BizException(ResultCode.BAD_REQUEST, "pageNum 必须大于等于 1");
        }
        if (pageSize < 1 || pageSize > MAX_PAGE_SIZE) {
            throw new BizException(ResultCode.BAD_REQUEST, "pageSize 必须在 1 到 100 之间");
        }
        long offset = (long) (pageNum - 1) * pageSize;
        if (offset > Integer.MAX_VALUE) {
            throw new BizException(ResultCode.BAD_REQUEST, "分页偏移量过大");
        }
        return (int) offset;
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private void validateLength(String value, int maxLength, String fieldName) {
        if (value != null && value.length() > maxLength) {
            throw new BizException(ResultCode.BAD_REQUEST, fieldName + "长度不能超过 " + maxLength + " 个字符");
        }
    }
}
