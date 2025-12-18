package org.example.bookstorebackend.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户实体（对应数据库 customers 表，含客户端/管理员通用字段）
 */
@Data
public class User {
    /**
     * 客户登录ID（主键，接口中称 userId）
     */
    private String userId;

    /**
     * 登录密码（加密存储）
     */
    private String password;

    /**
     * 真实姓名
     */
    private String name;

    /**
     * 默认地址
     */
    private String address;

    /**
     * 邮箱（唯一）
     */
    private String email;

    /**
     * 联系电话
     */
    private String phone;

    /**
     * 账户余额
     */
    private BigDecimal accountBalance;

    /**
     * 信用等级（1-5级）
     */
    private Integer creditRating;

    /**
     * 透支额度
     */
    private BigDecimal creditLimit;

    /**
     * 累计购书金额
     */
    private BigDecimal totalPurchase;

    /**
     * 注册时间
     */
    private LocalDateTime registerTime;

    /**
     * 角色（USER/ADMIN，接口返回用）
     */
    private String role;

    /**
     * 账号状态（ENABLED/DISABLED，管理端操作用）
     */
    private String status;

    /**
     * 最后登录时间（管理端查看用）
     */
    private LocalDateTime lastLoginTime;
}