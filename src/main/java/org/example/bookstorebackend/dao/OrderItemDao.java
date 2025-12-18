package org.example.bookstorebackend.dao;

import org.example.bookstorebackend.entity.OrderItem;

import java.util.List;

public interface OrderItemDao {
    /**
     * 新增订单明细
     */
    void addOrderItem(OrderItem orderItem);

    /**
     * 根据订单ID查询明细
     */
    List<OrderItem> findItemsByOrderId(Integer orderId);
}