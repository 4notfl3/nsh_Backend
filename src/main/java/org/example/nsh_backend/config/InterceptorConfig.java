package org.example.nsh_backend.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * @author notfl
 * @date 2026/7/23 14:56
 */
@Configuration
public class InterceptorConfig implements WebMvcConfigurer  {

    @Autowired
    private TokenInterceptor  tokenInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry){
        registry.addInterceptor(tokenInterceptor)
                .addPathPatterns("/**")                       // 拦截所有请求
                .excludePathPatterns("/api/login", "/api/register", "/api/guest-login"); // 放行登录/注册
    }
}
