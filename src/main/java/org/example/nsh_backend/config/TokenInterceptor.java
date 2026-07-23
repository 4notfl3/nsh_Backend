package org.example.nsh_backend.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.nsh_backend.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * @author notfl
 * @date 2026/7/23 14:26
 */
@Component
public class TokenInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtils jwtUtils;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        //放行登录和注册接口
        String path = request.getRequestURI();
        if (path.contains("/api/login") | path.contains("/api/register")){
            return true;
        }

        //请求头获取 token
        String authHeader  = request.getHeader("Authorization ");
        if(authHeader  == null || !authHeader .startsWith("Bearer ")){
            response.setStatus(401);
            response.getWriter().write("未登录或 token 格式错误");
            return false;
        }

        //去掉 "Bearer " 前缀，得到真正的 token
        String token = authHeader.substring(7);

        //验证 token 有效性
        if (!jwtUtils.validateToken(token)){
            response.setStatus(401);
            response.getWriter().write("Token 无效或已过期");
            return false;
        }
        // 可选：把解析出的用户信息存到 request 中，供后续 Controller 使用
        String username = jwtUtils.getUsernameFromToken(token);
        request.setAttribute("currentUser", username);

        return true;
    }
}
