package org.example.nsh_backend.controller;

import org.example.nsh_backend.entity.User;
import org.example.nsh_backend.mapper.UserMapper;
import org.example.nsh_backend.utils.JwtUtils;
import org.example.nsh_backend.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author notfl
 * @date 2026/7/23 15:03
 */
@RestController
public class UserController {

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private UserMapper userMapper;

    @GetMapping("api/user/info")
    public Result<User> getCurrentUser(@RequestHeader("Authorization") String authHeader){
        //提取 token
        String token = authHeader.substring(7);

        String username = jwtUtils.getUsernameFromToken(token);

        //根据用户名查数据库（不返回密码）
        User user = userMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>()
                        .eq(User::getUsername, username)
        );
        user.setPassword(null); // 清空密码，防止泄露

        return Result.success(user);
    }
}
