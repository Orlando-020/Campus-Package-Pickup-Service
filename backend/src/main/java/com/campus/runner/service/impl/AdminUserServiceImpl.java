package com.campus.runner.service.impl;

import com.campus.runner.common.BizException;
import com.campus.runner.common.PageResult;
import com.campus.runner.common.ResultCode;
import com.campus.runner.entity.SysUser;
import com.campus.runner.mapper.SysUserMapper;
import com.campus.runner.service.AdminUserService;
import com.campus.runner.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * 管理员用户管理业务实现。
 */
@Service
@RequiredArgsConstructor
public class AdminUserServiceImpl implements AdminUserService {

    private static final String ROLE_USER = "USER";
    private static final String ROLE_RUNNER = "RUNNER";
    private static final String ROLE_ADMIN = "ADMIN";
    private static final Set<String> ROLES = Set.of(ROLE_USER, ROLE_RUNNER, ROLE_ADMIN);
    private static final int STATUS_DISABLED = 0;
    private static final int STATUS_ENABLED = 1;
    private static final int CERT_NOT_CERTIFIED = 0;
    private static final int CERT_APPROVED = 2;
    private static final int MAX_PAGE_SIZE = 100;

    private final SysUserMapper sysUserMapper;

    @Override
    public PageResult<UserVO> listUsers(String role, String username, int pageNum, int pageSize) {
        int offset = resolveOffset(pageNum, pageSize);
        String roleFilter = normalizeRoleFilter(role);
        String keyword = StringUtils.hasText(username) ? username.trim() : null;
        long total = sysUserMapper.countAdminUserList(roleFilter, keyword);
        List<SysUser> users = total == 0
                ? List.of()
                : sysUserMapper.selectAdminUserList(roleFilter, keyword, offset, pageSize);
        return new PageResult<>(total, users.stream().map(UserVO::from).toList(), pageNum, pageSize);
    }

    @Override
    @Transactional
    public UserVO updateStatus(Long adminId, Long userId, Integer status) {
        if (userId == null) {
            throw new BizException(ResultCode.BAD_REQUEST, "用户 ID 不能为空");
        }
        if (status == null || (status != STATUS_DISABLED && status != STATUS_ENABLED)) {
            throw new BizException(ResultCode.BAD_REQUEST, "status 仅支持 1（启用）或 0（禁用）");
        }
        SysUser target = sysUserMapper.selectByIdForUpdate(userId);
        if (target == null) {
            throw new BizException(ResultCode.NOT_FOUND, "用户不存在");
        }
        if (status == STATUS_DISABLED && adminId != null && adminId.equals(userId)) {
            throw new BizException(ResultCode.BAD_REQUEST, "不能禁用当前登录管理员");
        }

        SysUser patch = new SysUser();
        patch.setId(userId);
        patch.setStatus(status);
        sysUserMapper.updateById(patch);
        return UserVO.from(sysUserMapper.selectById(userId));
    }

    @Override
    @Transactional
    public UserVO updateRole(Long adminId, Long userId, String role) {
        if (userId == null) {
            throw new BizException(ResultCode.BAD_REQUEST, "用户 ID 不能为空");
        }
        String targetRole = requireRole(role);
        SysUser target = sysUserMapper.selectByIdForUpdate(userId);
        if (target == null) {
            throw new BizException(ResultCode.NOT_FOUND, "用户不存在");
        }
        if (adminId != null && adminId.equals(userId) && !ROLE_ADMIN.equals(targetRole)) {
            throw new BizException(ResultCode.BAD_REQUEST, "不能修改当前登录管理员自己的角色");
        }
        if (ROLE_RUNNER.equals(targetRole) && !StringUtils.hasText(target.getPhone())) {
            throw new BizException(ResultCode.BAD_REQUEST, "该用户未提供电话，不能设为跑腿员");
        }

        SysUser patch = new SysUser();
        patch.setId(userId);
        patch.setRole(targetRole);
        // 保持角色与认证状态一致：RUNNER 直接视为已认证；USER/ADMIN 清空认证状态
        patch.setCertStatus(ROLE_RUNNER.equals(targetRole) ? CERT_APPROVED : CERT_NOT_CERTIFIED);
        sysUserMapper.updateById(patch);
        return UserVO.from(sysUserMapper.selectById(userId));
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

    private String normalizeRoleFilter(String role) {
        if (!StringUtils.hasText(role)) {
            return null;
        }
        return requireRole(role);
    }

    private String requireRole(String role) {
        if (!StringUtils.hasText(role)) {
            throw new BizException(ResultCode.BAD_REQUEST, "role 不能为空");
        }
        String normalized = role.trim().toUpperCase(Locale.ROOT);
        if (!ROLES.contains(normalized)) {
            throw new BizException(ResultCode.BAD_REQUEST, "role 仅支持 USER、RUNNER、ADMIN");
        }
        return normalized;
    }
}
