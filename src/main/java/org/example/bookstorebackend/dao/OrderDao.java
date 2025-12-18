package org.example.bookstorebackend.dao;

import org.example.bookstorebackend.common.PageResult;
import org.example.bookstorebackend.entity.Order;

public interface OrderDao {
    /**
     * 新增订单
     */
    Integer addOrder(Order order);

    /**
     * 分页查询用户订单
     */
    PageResult<Order> findMyOrders(String userId, Integer pageNum, Integer pageSize, String status);

    /**
     * 根据ID查询订单
     */
    Order findOrderById(Integer orderId);

    /**
     * 更新订单状态
     */
    void updateOrderStatus(Order order);

    /**
     * 更新订单归还信息
     */
    //void updateOrderReturnInfo(Order order);
}