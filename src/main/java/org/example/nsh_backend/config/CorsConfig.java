package org.example.nsh_backend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * @author notfl
 * @date 2026/7/21 18:52
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    // 重写父类的添加跨域映射方法
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")              // 对所有接口生效（/** 表示任意路径）
                .allowedOriginPatterns("*")     // 允许所有前端域名（* 允许所有）
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS") // 允许的请求方式
                .allowCredentials(true)         // 允许携带 Cookie（前后端分离项目如果要用 Session 就开）
                .maxAge(3600);                  // 预检请求的有效期（单位秒），3600秒=1小时，减少 OPTIONS 请求
    }
}