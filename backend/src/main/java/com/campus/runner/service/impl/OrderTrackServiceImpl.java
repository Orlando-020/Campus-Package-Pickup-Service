package com.campus.runner.service.impl;

import com.campus.runner.entity.OrderTrack;
import com.campus.runner.enums.OrderStatus;
import com.campus.runner.interceptor.JwtInterceptor;
import com.campus.runner.mapper.OrderTrackMapper;
import com.campus.runner.service.OrderTrackService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 订单轨迹记录实现。
 *
 * <p>operatorId 从当前 HTTP 请求的 userId attribute 中读取（由 JwtInterceptor 写入）；
 * 在无 Web 请求的上下文（例如定时任务或单元测试）中为 null。创建订单时 from 为 null，
 * 其余情况必须满足 {@link OrderStatus#canTransfer(OrderStatus, OrderStatus)}。
 */
@Service
@RequiredArgsConstructor
public class OrderTrackServiceImpl implements OrderTrackService {

    private final OrderTrackMapper orderTrackMapper;

    @Override
    @Transactional
    public void recordTrack(Long orderId, OrderStatus from, OrderStatus to, String description) {
        if (orderId == null || to == null || !StringUtils.hasText(description)) {
            throw new IllegalArgumentException("订单轨迹参数不完整");
        }
        if (from == null) {
            if (to != OrderStatus.PENDING) {
                throw new IllegalStateException("只有创建订单时变更前状态才允许为空");
            }
        } else if (!OrderStatus.canTransfer(from, to)) {
            throw new IllegalStateException("非法的订单状态流转：" + from + " -> " + to);
        }

        insertTrack(orderId, from, to, description);
    }

    @Override
    @Transactional
    public void recordAdminTrack(Long orderId, OrderStatus from, OrderStatus to, String description) {
        if (orderId == null || from == null || to == null || !StringUtils.hasText(description)) {
            throw new IllegalArgumentException("订单轨迹参数不完整");
        }
        insertTrack(orderId, from, to, description);
    }

    private void insertTrack(Long orderId, OrderStatus from, OrderStatus to, String description) {
        OrderTrack track = new OrderTrack();
        track.setOrderId(orderId);
        track.setFromStatus(from);
        track.setToStatus(to);
        track.setOperatorId(currentUserId());
        track.setDescription(description.trim());
        orderTrackMapper.insert(track);
    }

    /**
     * 获取当前请求的登录用户 ID；非 Web 请求上下文返回 null。
     */
    private Long currentUserId() {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (attributes instanceof ServletRequestAttributes servletRequestAttributes) {
            Object value = servletRequestAttributes.getRequest().getAttribute(JwtInterceptor.ATTR_USER_ID);
            if (value instanceof Long userId) {
                return userId;
            }
        }
        return null;
    }
}
