package org.example.bookstorebackend.dao.impl;

import org.example.bookstorebackend.dao.BaseDao;
import org.example.bookstorebackend.dao.PurchaseItemDao;
import org.example.bookstorebackend.entity.PurchaseItem;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class PurchaseItemDaoImpl extends BaseDao implements PurchaseItemDao {

    @Override
    public void addPurchaseItem(PurchaseItem purchaseItem) {
        String sql = """
                INSERT INTO purchase_order_items (order_id, book_id, quantity, unit_price, supplier_price, remark)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        jdbcTemplate.update(sql,
                purchaseItem.getOrderId(),
                purchaseItem.getBookId(),
                purchaseItem.getQuantity(),
                purchaseItem.getUnitPrice(),
                purchaseItem.getSupplierPrice(),
                purchaseItem.getRemark()
        );
    }

    @Override
    public List<PurchaseItem> findItemsByPurchaseId(Integer purchaseId) {
        String sql = "SELECT * FROM purchase_order_items WHERE order_id = ?";
        return jdbcTemplate.query(sql, getRowMapper(PurchaseItem.class), purchaseId);
    }

    @Override
    public void updateRemark(String remark, String bookId, Integer orderId) {
        String sql = """
                UPDATE purchase_order_items 
                SET remark = ? 
                WHERE book_id = ? AND order_Id = ?
                """;
        jdbcTemplate.update(sql, remark, bookId, orderId);
    }
}