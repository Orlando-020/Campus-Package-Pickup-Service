package com.campus.runner.service;

import com.campus.runner.common.PageResult;
import com.campus.runner.dto.ContactMessageCreateRequest;
import com.campus.runner.dto.ContactReplyRequest;
import com.campus.runner.vo.ContactMessageVO;

import java.util.List;

/**
 * 发布方/接单方联系管理员的消息业务接口。
 */
public interface ContactMessageService {

    /**
     * 发布方或接单跑腿员提交留言；orderId 可选，不为空时必须是当前用户参与的订单。
     */
    ContactMessageVO createMessage(Long userId, ContactMessageCreateRequest request);

    /**
     * 查询当前用户自己的留言及管理员回复，可按订单筛选。
     */
    List<ContactMessageVO> listMyMessages(Long userId, Long orderId);

    /**
     * 管理员分页查看所有联系消息，可按 PENDING/REPLIED 状态筛选。
     */
    PageResult<ContactMessageVO> listAdminMessages(String status, int pageNum, int pageSize);

    /**
     * 管理员回复留言，更新回复内容、回复人与回复时间。
     */
    ContactMessageVO reply(Long adminId, Long messageId, ContactReplyRequest request);
}
