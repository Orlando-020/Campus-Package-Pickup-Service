package com.campus.runner.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 角色权限注解：标注在 Controller 类或方法上，要求当前登录用户的角色在 {@link #value()} 中。
 *
 * <p>方法上的注解优先于类上的注解；由 {@code JwtInterceptor} 在 HandlerMethod 上读取并校验，
 * 当前角色不在允许列表时返回 403 与统一 {@code Result}。
 */
@Documented
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequireRole {

    /**
     * 允许访问的角色，例如 {@code {"USER"}} 或 {@code {"USER", "ADMIN"}}。
     */
    String[] value();
}
