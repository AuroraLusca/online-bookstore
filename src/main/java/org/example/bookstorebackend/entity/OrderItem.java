package org.example.bookstorebackend.entity;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 订单明细实体（对应数据库 order_items 表）
 */
@Data
public class OrderItem {
    /**
     * 明细ID（主键，自增）
     */
    private Integer id;

    /**
     * 所属订单ID（外键关联 customer_orders.order_id）
     */
    private Integer orderId;

    /**
     * 图书ID（外键关联 books.book_id）
     */
    private String bookId;

    /**
     * 订购数量
     */
    private Integer quantity;

    /**
     * 订购单价
     */
    private BigDecimal unitPrice;

    /**
     * 已发货数量
     */
    private Integer shippedQuantity;

    /**
     * 图书标题（冗余字段，方便展示）
     */
    private String bookTitle;

    /**
     * 图书封面（冗余字段，方便展示）
     */
    private String coverImage;
}