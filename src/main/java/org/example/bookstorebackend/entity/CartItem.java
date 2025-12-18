package org.example.bookstorebackend.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 购物车项实体（对应数据库 cart_items 表，需自行创建该表）
 */
@Data
public class CartItem {
    /**
     * 购物车项ID（主键，自增）
     */
    private Integer id;

    /**
     * 用户ID（外键关联 customers.customer_id）
     */
    private String userId;

    /**
     * 图书ID（外键关联 books.book_id）
     */
    private String bookId;

    /**
     * 图书标题（冗余字段，方便展示）
     */
    private String bookTitle;

    /**
     * 图书封面（冗余字段）
     */
    private String coverImage;

    /**
     * 图书单价（加入购物车时的价格，防止后续价格变动）
     */
    private BigDecimal price;

    /**
     * 选购数量
     */
    private Integer quantity;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}