package org.example.bookstorebackend.entity;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 采购单明细实体（对应数据库 purchase_order_items 表）
 */
@Data
public class PurchaseItem {
    /**
     * 明细ID（主键，自增）
     */
    private Integer id;

    /**
     * 所属采购单ID（外键关联 purchase_orders.order_id）
     */
    private Integer orderId;

    /**
     * 图书ID（外键关联 books.book_id）
     */
    private String bookId;

    /**
     * 采购数量
     */
    private Integer quantity;

    /**
     * 采购单价
     */
    private BigDecimal unitPrice;

    /**
     * 供应商供货价（冗余 book_suppliers 表）
     */
    private BigDecimal supplierPrice;

    /**
     * 单本图书采购备注
     */
    private String remark;

    /**
     * 实际到货数量（确认到货时更新）
     */
    private Integer actualQuantity;

    /**
     * 图书标题（冗余字段，方便展示）
     */
    private String bookTitle;
}