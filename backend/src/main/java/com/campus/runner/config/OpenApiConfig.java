package com.campus.runner.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springdoc.core.customizers.OpenApiCustomizer;

/**
 * OpenAPI 3 文档元数据与 JWT 安全方案配置。
 *
 * <p>springdoc 据此生成 {@code /v3/api-docs}，Knife4j 5 通过自带的 UI WebJar 提供
 * {@code /doc.html} 交互式文档。Token 通过 HTTP Bearer 方案传递，供 Knife4j /
 * Swagger UI 的 Authorize 功能使用。
 */
@Configuration
public class OpenApiConfig {

    /**
     * OpenAPI components 中的 JWT 安全方案名称，与控制器上的
     * {@code @SecurityRequirement(name = "BearerAuth")} 对应。
     */
    public static final String SECURITY_SCHEME_NAME = "BearerAuth";

    @Bean
    public OpenAPI campusRunnerOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("校园跑腿代取平台 API")
                        .version("1.0.0")
                        .description("""
                                校园跑腿代取平台后端接口文档。

                                - 所有业务接口统一以 `/api` 为前缀；
                                - 除用户注册、登录和 `GET /api/captcha/slider` 外，接口均需要在请求头携带 `Authorization: Bearer <token>`；
                                - 统一响应格式为 `Result{code,message,data}`，`code` 与 HTTP 状态码保持一致，`message` 为提示信息，`data` 为业务数据；
                                - Knife4j 交互式文档入口：`/doc.html`；OpenAPI JSON：`/v3/api-docs`。"""))
                .components(new Components()
                        .addSecuritySchemes(SECURITY_SCHEME_NAME, new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("登录接口返回的 JWT。点击 Authorize 后填入 token（无需手动添加 Bearer 前缀）。")));
    }

    /**
     * 发布订单与提交评价接口同时支持路径末尾带斜杠的兼容写法。
     * 该兼容路径与规范路径指向同一个接口，文档中只保留规范的 31 个接口路径。
     */
    @Bean
    public OpenApiCustomizer canonicalPathCustomizer() {
        return openApi -> {
            if (openApi.getPaths() == null) {
                return;
            }
            openApi.getPaths().keySet().removeIf(path -> path.length() > 1 && path.endsWith("/"));
        };
    }
}
