package org.example.bookstorebackend.dao.impl;

import org.example.bookstorebackend.dao.BaseDao;
import org.example.bookstorebackend.dao.OrderItemDao;
import org.example.bookstorebackend.entity.OrderItem;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class OrderItemDaoImpl extends BaseDao implements OrderItemDao {

    @Override
    public void addOrderItem(OrderItem orderItem) {
        String sql = """
                INSERT INTO order_items (order_id, book_id, quantity, unit_price, shipped_quantity)
                VALUES (?, ?, ?, ?, ?)
                """;
        jdbcTemplate.update(sql,
                orderItem.getOrderId(),
                orderItem.getBookId(),
                orderItem.getQuantity(),
                orderItem.getUnitPrice(),
                orderItem.getShippedQuantity()
        );
    }

    @Override
    public List<OrderItem> findItemsByOrderId(Integer orderId) {
        String sql = "SELECT * FROM order_items WHERE order_id = ?";
        return jdbcTemplate.query(sql, getRowMapper(OrderItem.class), orderId);
    }
}