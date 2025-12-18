package org.example.bookstorebackend.dao;

import org.example.bookstorebackend.common.PageResult;
import org.example.bookstorebackend.entity.Purchase;

public interface PurchaseDao {
    /**
     * 新增采购单
     */
    Integer addPurchase(Purchase purchase);

    /**
     * 分页查询采购单列表
     */
    PageResult<Purchase> findPurchaseList(Integer pageNum, Integer pageSize, String status);

    /**
     * 根据ID查询采购单
     */
    Purchase findPurchaseById(Integer purchaseId);

    /**
     * 更新采购单状态
     */
    void updatePurchaseStatus(Purchase purchase);
}