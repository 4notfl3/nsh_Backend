package org.example.nsh_backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.nsh_backend.entity.User;
import lombok.Data;
import org.example.nsh_backend.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.example.nsh_backend.utils.JwtUtils;
import org.example.nsh_backend.utils.Result;

import java.util.HashMap;
import java.util.Map;

/**
 * @author notfl
 * @date 2026/7/21 17:18
 */
@RestController
@CrossOrigin(originPatterns = "*", allowCredentials = "true")
public class LoginController {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtils jwtUtils;

    //比对密码
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    //接受前端请求数据
    @Data
    public static class LoginReq{
        private String username;
        private String password;
    }

    //注册
    @PostMapping("/api/register")
    public Result<String> register(@RequestBody LoginReq req){
        //校验
        if (req.getUsername() == null || req.getUsername().trim().isEmpty()){
            return Result.error(400,"用户名不能为空");
        }
        if (req.getPassword() == null || req.getPassword().length() <6){
            return  Result.error(400,"密码长度不能少于6位");
        }

        //用户名是否被占用
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername,req.getUsername());
        User existUser = userMapper.selectOne(wrapper);
        if (existUser != null){
            return Result.error(400,"用户名已存在");
        }

        //加密密码，创建用户
        User newUser = new User();
        newUser.setUsername(req.getUsername());
        newUser.setPassword(passwordEncoder.encode(req.getPassword()));//加密
        newUser.setRole("user");

        //插入数据
        userMapper.insert(newUser);

        return Result.success("注册成功");

    }

    //登录校验
    @PostMapping("/api/login")
    public Result<Map<String, Object>> login(@RequestBody LoginReq req ){
        // 1. 用 MyBatis-Plus 构造查询条件：where username = 前端传的值
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, req.getUsername());

        // 2. 执行查询：select * from users where username = ?
        User user = userMapper.selectOne(wrapper);

        // 校验用户是否存在
        if(user == null){
            return Result.error(401,"用户未存在");
        }
        // 比对密码
        if(!passwordEncoder.matches(req.getPassword(), user.getPassword())){
            return Result.error(401,"用户名或密码错误");
        }
        String token = jwtUtils.generateToken(user.getId(), user.getUsername());

        // 6. 组装要返回给前端的数据（注意：绝对不能把 user.getPassword() 放进去！）
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);

        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("role", user.getRole());   // 即使没用到，也先返回，以后做权限控制
        data.put("userInfo", userInfo);

        // 7. 包装成 Result 统一格式返回
        return Result.success(data);
    }

    // 游客登录 - 生成临时凭证
    @PostMapping("/api/guest-login")
    public Result<Map<String, Object>> guestLogin() {
        // 1. 固定游客 ID（比如 0），角色标记为 "guest"
        String token = jwtUtils.generateToken(0, "游客");

        // 2. 组装返回数据（和普通登录格式保持一致）
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);

        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", 0);
        userInfo.put("username", "游客");
        userInfo.put("role", "guest");
        data.put("userInfo", userInfo);

        return Result.success(data);
    }
}
