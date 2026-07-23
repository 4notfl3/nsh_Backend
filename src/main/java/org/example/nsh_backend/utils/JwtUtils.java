package org.example.nsh_backend.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * @author notfl
 * @date 2026/7/21 17:04
 */
@Component
public class JwtUtils {
    @Value("${jwt.secret:abcd1234abcd1234abcd1234abcd1234}")
    private String secret;

    @Value("${jwt.expire:7200000}")
    private Long expire;

    //生成Token
    public String generateToken(Integer userId,String username){
        Map<String,Object> claims = new HashMap<>();
        claims.put("userId",userId);
        claims.put("username",username);

        //根据密钥字符串生成一个 HMAC-SHA 算法的签名密钥对象
        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));


        // 3. 使用 JJWT 的构建器开始生成 JWT
        return Jwts.builder()
                .claims(claims)                              // 设置载荷（用户信息）
                .issuedAt(new Date())                       // 设置签发时间（当前时间）
                .expiration(new Date(System.currentTimeMillis() + expire)) // 设置过期时间
                .signWith(key)                              // 用密钥签名，防止伪造
                .compact();                                 // 压缩成最终的字符串（如 eyJhbGci...）
    }

    //从 token 中获取用户名
    public String getUsernameFromToken(String token) {
        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return claims.get("username", String.class);
    }

    //从 Token 中获取用户 ID
    public Integer getUserIdFromToken(String token){
        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return claims.get("userId",Integer.class);
    }

    //验证 token 是否有效
    public Boolean validateToken(String token){
        try{
            SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
            Jwts.parser().verifyWith(key).build().parseSignedClaims(token);
            return true;
        }catch (Exception e){
            return false;
        }
    }

}
