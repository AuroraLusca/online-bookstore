package org.example.bookstorebackend.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 密码加密验证工具类
 * 基于BCrypt算法（不可逆、加盐），安全适配用户密码存储/验证
 */
public class PasswordUtil {
    /**
     * BCrypt加密器（线程安全，全局单例）
     */
    private static final BCryptPasswordEncoder PASSWORD_ENCODER = new BCryptPasswordEncoder();

    // 私有构造器，禁止实例化
    private PasswordUtil() {}

    /**
     * 加密原始密码（生成带盐的哈希值）
     * @param rawPassword 原始密码（用户输入的明文）
     * @return 加密后的密码字符串（长度60位，包含盐值）
     */
    public static String encryptPassword(String rawPassword) {
        if (rawPassword == null || rawPassword.isEmpty()) {
            throw new IllegalArgumentException("密码不能为空");
        }
        return PASSWORD_ENCODER.encode(rawPassword);
    }

    /**
     * 验证原始密码是否匹配加密后的密码
     * @param rawPassword 原始密码（用户登录输入的明文）
     * @param encodedPassword 加密后的密码（数据库存储的哈希值）
     * @return true=匹配，false=不匹配
     */
    public static boolean matchPassword(String rawPassword, String encodedPassword) {
        if (rawPassword == null || encodedPassword == null) {
            return false;
        }
        return PASSWORD_ENCODER.matches(rawPassword, encodedPassword);
    }

    /**
     * 生成默认初始密码（管理员创建用户时使用）
     * @return 默认密码（如"123456"）+ 加密后的值
     */
    public static String generateDefaultPassword() {
        String defaultPwd = "123456";
        return encryptPassword(defaultPwd);
    }
}