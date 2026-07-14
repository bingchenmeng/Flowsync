/**
 * 文件功能：配置跨域访问，让 Vite 前端可以请求 Spring Boot 后端。
 * 文件联系：浏览器发送前端请求时由 Spring MVC 自动应用本配置；
 * 它配合 ProjectController 等 REST 控制器工作，不负责具体业务逻辑。
 */
package com.flowsync.backend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")           // 开发阶段允许所有来源
                .allowedMethods("*")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }
}