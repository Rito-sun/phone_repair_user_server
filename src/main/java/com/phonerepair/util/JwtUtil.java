package com.phonerepair.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Map;

/*
 *   处理 JWT（JSON Web Token）认证的核心工具类
 *   （适配 jjwt 0.12.3+ 版本）
 */
@Component
public class JwtUtil {

    // 1. 密钥（相当于"印章"）
    @Value("${jwt.secret:phone-repair-jwt-secret-key-2025-phone-repair-system-default-secret}")
    private String secret;

    // 2. 有效期（24小时）
    @Value("${jwt.expiration:86400000}") // 默认24小时
    private Long expiration;

    // 生成安全的签名密钥
    private SecretKey getSigningKey() {
        // 注意：密钥长度至少需要256位（32字节）
        if (secret.length() < 32) {
            // 如果密钥太短，进行填充
            String paddedSecret = secret;
            while (paddedSecret.length() < 32) {
                paddedSecret += "0";
            }
            secret = paddedSecret.substring(0, 32);
        }
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    // 生成token（制作电影票）
    public String generateToken(Map<String, Object> claims) {
        return Jwts.builder()
                .claims(claims)   // 票面信息：用户ID、邮箱等（新版API）
                .issuedAt(new Date())  // 购票时间
                .expiration(new Date(System.currentTimeMillis() + expiration)) // 过期时间
                .signWith(getSigningKey()) // 自动选择算法（新版API）
                .compact(); // 制作完成
    }

    // 获取JWT解析器
    private JwtParser getJwtParser() {
        return Jwts.parser()
                .verifyWith(getSigningKey())  // 新版用 verifyWith
                .build();
    }

    // 解析Token（读取票面信息）
    public Claims getClaimsFromToken(String token) {
        return getJwtParser()
                .parseSignedClaims(token)  // 新版用 parseSignedClaims
                .getPayload();
    }

    // 验证Token（验票）
    public boolean validateToken(String token) {
        try {
            getClaimsFromToken(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // 获取用户ID（从票上读座位号）
    public Long getUserIdFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        Object userId = claims.get("userId");
        if (userId instanceof Integer) {
            return ((Integer) userId).longValue();
        } else if (userId instanceof Long) {
            return (Long) userId;
        } else {
            return Long.valueOf(userId.toString());
        }
    }

    // 获取邮箱
    public String getEmailFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        return claims.get("email", String.class);
    }

    // 获取用户名
    public String getUsernameFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        return claims.get("username", String.class);
    }
}