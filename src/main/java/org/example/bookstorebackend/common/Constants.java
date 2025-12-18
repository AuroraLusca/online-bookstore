package org.example.bookstorebackend.common;

/**
 * 系统通用常量类
 * 集中管理角色、状态、JWT、错误码等常量，避免硬编码
 */
public class Constants {
    // ===================== 角色常量 =====================
    /** 普通用户角色 */
    public static final String ROLE_USER = "USER";
    /** 管理员角色 */
    public static final String ROLE_ADMIN = "ADMIN";

    // ===================== 用户状态常量 =====================
    /** 用户账号启用 */
    public static final String USER_STATUS_ENABLED = "ENABLED";
    /** 用户账号禁用 */
    public static final String USER_STATUS_DISABLED = "DISABLED";

    // ===================== 订单状态常量（对应customer_orders表） =====================
    /** 订单-待付款 */
    public static final String ORDER_STATUS_PENDING = "pending";
    /** 订单-已付款 */
    public static final String ORDER_STATUS_PAID = "paid";
    /** 订单-已发货 */
    public static final String ORDER_STATUS_SHIPPED = "shipped";
    /** 订单-已完成 */
    public static final String ORDER_STATUS_COMPLETED = "completed";
    /** 订单-已取消 */
    public static final String ORDER_STATUS_CANCELLED = "cancelled";
    /** 订单-已归还（借书场景扩展） */
    public static final String ORDER_STATUS_RETURNED = "returned";
    /** 订单-逾期 */
    public static final String ORDER_STATUS_OVERDUE = "overdue";

    // ===================== 采购单状态常量（对应purchase_orders表） =====================
    /** 采购单-待收货 */
    public static final String PURCHASE_STATUS_PENDING = "pending";
    /** 采购单-已收货 */
    public static final String PURCHASE_STATUS_RECEIVED = "received";
    /** 采购单-已取消 */
    public static final String PURCHASE_STATUS_CANCELLED = "cancelled";

    // ===================== 缺书记录状态 =====================
    /** 缺书记录-未解决 */
    public static final Boolean SHORTAGE_UNRESOLVED = false;
    /** 缺书记录-已解决 */
    public static final Boolean SHORTAGE_RESOLVED = true;

    // ===================== JWT相关常量 =====================
    /** JWT签名密钥（生产环境需替换为安全密钥，可配置在application.properties） */
    public static final String JWT_SECRET = "bookstore_2025_secret_key_123456";
    /** JWT过期时间（7天，单位：毫秒） */
    public static final Long JWT_EXPIRE = 604800000L;

    // ===================== 响应码常量 =====================
    /** 成功响应码 */
    public static final Integer SUCCESS_CODE = 200;
    /** 参数错误响应码 */
    public static final Integer PARAM_ERROR_CODE = 400;
    /** 未认证（登录）响应码 */
    public static final Integer UNAUTHORIZED_CODE = 401;
    /** 权限不足响应码 */
    public static final Integer FORBIDDEN_CODE = 403;
    /** 资源不存在响应码 */
    public static final Integer NOT_FOUND_CODE = 404;
    /** 资源冲突响应码 */
    public static final Integer CONFLICT_CODE = 409;
    /** 服务器内部错误响应码 */
    public static final Integer SERVER_ERROR_CODE = 500;

    // ===================== 分页默认值 =====================
    /** 默认页码 */
    public static final Integer DEFAULT_PAGE_NUM = 1;
    /** 默认每页条数 */
    public static final Integer DEFAULT_PAGE_SIZE = 10;
    /** 最大每页条数（防止查询过多数据） */
    public static final Integer MAX_PAGE_SIZE = 50;

    // ===================== 业务限制常量 =====================
    /** 最大借书天数 */
    public static final Integer MAX_BORROW_DAYS = 30;
    /** 最小借书天数 */
    public static final Integer MIN_BORROW_DAYS = 1;
    /** 单本图书最大订购数量 */
    public static final Integer MAX_ORDER_QUANTITY = 10;
}