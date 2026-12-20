package com.campus.runner.config;

import com.campus.runner.interceptor.JwtInterceptor;
import com.campus.runner.interceptor.AccountStatusInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Web MVC 配置：注册 JWT 拦截器及账号实时状态校验拦截器，放行登录、注册和滑动验证码接口；
 * 同时把本地上传目录映射为 /uploads/** 静态资源。
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final JwtInterceptor jwtInterceptor;
    private final AccountStatusInterceptor accountStatusInterceptor;
    private final String uploadDir;

    public WebMvcConfig(JwtInterceptor jwtInterceptor,
                        AccountStatusInterceptor accountStatusInterceptor,
                        @Value("${app.upload.dir:upload}") String uploadDir) {
        this.jwtInterceptor = jwtInterceptor;
        this.accountStatusInterceptor = accountStatusInterceptor;
        this.uploadDir = uploadDir;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns("/api/user/login", "/api/user/register", "/api/captcha/slider")
                .order(1);
        registry.addInterceptor(accountStatusInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns("/api/user/login", "/api/user/register", "/api/captcha/slider")
                .order(2);
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path path = Paths.get(uploadDir).toAbsolutePath().normalize();
        String location = path.toUri().toString();
        if (!location.endsWith("/")) {
            location += "/";
        }
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(location);
    }
}
