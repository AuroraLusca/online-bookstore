package org.example.bookstorebackend.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.example.bookstorebackend.common.Constants;
import org.example.bookstorebackend.entity.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT令牌工具类（修复Base64Url兼容问题，适配jjwt 0.9.1）
 */
public class JwtUtil {
    // 新增日志：便于排查Token生成/解析错误
    private static final Logger log = LoggerFactory.getLogger(JwtUtil.class);

    /**
     * 1. 修复：HS256要求密钥是Base64编码的字符串，先对原始密钥做Base64Url编码
     * （确保Constants.JWT_SECRET至少32个字符，否则HS256算法不生效）
     */
    private static final String SECRET = Base64.getUrlEncoder().withoutPadding()
            .encodeToString(Constants.JWT_SECRET.getBytes());

    /**
     * JWT过期时间（7天，单位：毫秒）
     */
    private static final Long EXPIRE = Constants.JWT_EXPIRE;

    // 私有构造器，禁止实例化
    private JwtUtil() {}

    /**
     * 生成JWT令牌（修复Base64Url编码问题）
     * @param user 用户信息（核心字段：userId、role）
     * @return JWT令牌字符串（符合Base64Url规范）
     */
    public static String generateToken(User user) {
        try {
            // 1. 构建JWT的payload（载荷）参数
            Map<String, Object> claims = new HashMap<>();
            claims.put("userId", user.getUserId()); // 存储用户ID（客户登录ID）
            claims.put("role", user.getRole());     // 存储角色（USER/ADMIN）
            claims.put("username", user.getName());// 存储用户名（方便前端展示）

            // 2. 生成JWT令牌（关键：用Base64Url编码的密钥签名）
            return Jwts.builder()
                    .setClaims(claims)                // 设置载荷
                    .setIssuedAt(new Date())          // 设置签发时间
                    .setExpiration(new Date(System.currentTimeMillis() + EXPIRE)) // 过期时间
                    .signWith(SignatureAlgorithm.HS256, SECRET) // 用Base64Url编码的密钥签名
                    .compact();
        } catch (Exception e) {
            log.error("生成JWT Token失败！用户ID：{}，异常：", user.getUserId(), e);
            throw new RuntimeException("Token生成失败：" + e.getMessage());
        }
    }

    /**
     * 解析JWT令牌，获取所有载荷信息（修复Base64Url解码问题）
     * @param token JWT令牌
     * @return 载荷Claims对象
     * @throws Exception 解析失败（令牌无效/过期/签名错误/Base64编码错误）
     */
    public static Claims parseToken(String token) throws Exception {
        // 前置校验：空Token直接抛异常
        if (token == null || token.trim().isEmpty()) {
            throw new IllegalArgumentException("JWT Token不能为空");
        }
        // 修复：JJWT 0.9.1 解析时自动兼容Base64Url（因密钥已做Base64Url编码）
        Jws<Claims> jws = Jwts.parser()
                .setSigningKey(SECRET) // 用Base64Url编码的密钥验证签名
                .parseClaimsJws(token);
        return jws.getBody();
    }

    /**
     * 【新增】过滤器适配方法：从Token提取用户ID（封装原有方法，捕获异常）
     * @param token JWT令牌
     * @return 用户ID（null=解析失败）
     */
    public static String extractUserId(String token) {
        try {
            return getUserIdFromToken(token);
        } catch (Exception e) {
            log.error("提取Token中的用户ID失败！异常：", e);
            return null;
        }
    }

    /**
     * 【新增】过滤器适配方法：从Token提取用户角色（封装原有方法，捕获异常）
     * @param token JWT令牌
     * @return 用户角色（null=解析失败）
     */
    public static String extractRole(String token) {
        try {
            return getRoleFromToken(token);
        } catch (Exception e) {
            log.error("提取Token中的用户角色失败！异常：", e);
            return null;
        }
    }

    /**
     * 从JWT令牌中提取用户ID（原有方法，保留）
     * @param token JWT令牌
     * @return 用户ID（客户登录ID）
     * @throws Exception 解析失败
     */
    public static String getUserIdFromToken(String token) throws Exception {
        Claims claims = parseToken(token);
        return claims.get("userId", String.class);
    }

    /**
     * 从JWT令牌中提取用户角色（原有方法，保留）
     * @param token JWT令牌
     * @return 角色（USER/ADMIN）
     * @throws Exception 解析失败
     */
    public static String getRoleFromToken(String token) throws Exception {
        Claims claims = parseToken(token);
        return claims.get("role", String.class);
    }

    /**
     * 验证JWT令牌是否有效（未过期+签名正确+Base64编码合法）
     * @param token JWT令牌
     * @return true=有效，false=无效
     */
    public static boolean validateToken(String token) {
        try {
            Claims claims = parseToken(token);
            // 检查令牌是否过期
            boolean isExpired = claims.getExpiration().before(new Date());
            if (isExpired) {
                log.warn("JWT Token已过期！Token前20位：{}", token.substring(0, Math.min(token.length(), 20)) + "...");
                return false;
            }
            return true;
        } catch (IllegalArgumentException e) {
            log.error("JWT Token为空或格式错误！异常：", e);
            return false;
        } catch (Exception e) {
            log.error("JWT Token验证失败！异常：", e);
            return false;
        }
    }

    /**
     * 验证令牌是否为管理员角色
     * @param token JWT令牌
     * @return true=管理员，false=非管理员/令牌无效
     */
    public static boolean isAdminToken(String token) {
        try {
            String role = getRoleFromToken(token);
            return Constants.ROLE_ADMIN.equals(role);
        } catch (Exception e) {
            log.error("验证管理员Token失败！异常：", e);
            return false;
        }
    }
}