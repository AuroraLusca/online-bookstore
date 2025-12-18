package org.example.bookstorebackend.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 采购单实体（对应数据库 purchase_orders 表）
 */
@Data
public class Purchase {
    /**
     * 采购单ID（主键，自增，接口中称 purchaseId）
     */
    private Integer purchaseId;

    /**
     * 供应商ID（外键关联 suppliers.supplier_id）
     */
    private Integer supplierId;

    /**
     * 供应商名称（冗余字段，方便展示）
     */
    private String supplierName;

    /**
     * 下单日期
     */
    private LocalDateTime orderDate;

    /**
     * 采购总金额
     */
    private BigDecimal totalAmount;

    /**
     * 采购单状态（pending/received/cancelled）
     */
    private String status;

    /**
     * 收货日期
     */
    private LocalDateTime receiveDate;

    /**
     * 采购备注
     */
    private String remark;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 采购单明细列表（关联 purchase_order_items 表）
     */
    private List<PurchaseItem> items;
}