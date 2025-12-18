package org.example.bookstorebackend.dao;

import org.example.bookstorebackend.entity.PurchaseItem;

import java.util.List;

public interface PurchaseItemDao {
    /**
     * 新增采购明细
     */
    void addPurchaseItem(PurchaseItem purchaseItem);

    /**
     * 根据采购单ID查询明细
     */
    List<PurchaseItem> findItemsByPurchaseId(Integer purchaseId);

    /**
     * 更新评论
     */
    void updateRemark(String remark,String bookId, Integer purchaseId);
}