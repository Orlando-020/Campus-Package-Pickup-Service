package com.campus.runner.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 定时任务开关配置。
 *
 * <p>默认开启；测试 profile 通过 {@code app.order.auto-cancel.enabled=false} 关闭实际调度，
 * 测试中改为直接调用自动取消服务，避免定时任务在测试数据准备期间改动数据库。
 */
@Configuration
@EnableScheduling
@ConditionalOnProperty(name = "app.order.auto-cancel.enabled", havingValue = "true", matchIfMissing = true)
public class SchedulingConfig {
}
