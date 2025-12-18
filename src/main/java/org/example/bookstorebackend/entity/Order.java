package org.example.bookstorebackend.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 客户订单实体（对应数据库 customer_orders 表）
 */
@Data
public class Order {
    /**
     * 订单ID（主键，自增）
     */
    private Integer orderId;

    /**
     * 客户ID（外键关联 customers.customer_id）
     */
    private String userId;

    /**
     * 下单日期
     */
    private LocalDateTime orderDate;

    /**
     * 订单总金额
     */
    private BigDecimal totalAmount;

    /**
     * 发货地址
     */
    private String shippingAddress;

    /**
     * 订单状态（pending/paid/shipped/completed/cancelled/returned）
     */
    private String status;

    /**
     * 付款状态（0=未付款，1=已付款）
     */
    private Boolean paymentStatus;

    /**
     * 借书天数（客户端下单时传入）
     */
    private Integer borrowDays;

    /**
     * 实际归还日期（客户端归还图书时更新）
     */
    private LocalDateTime actualReturnDate;

    /**
     * 订单明细列表（关联 order_items 表）
     */
    private List<OrderItem> items;

    /**
     * 更新时间（接口返回用）
     */
    private LocalDateTime updatedAt;
}