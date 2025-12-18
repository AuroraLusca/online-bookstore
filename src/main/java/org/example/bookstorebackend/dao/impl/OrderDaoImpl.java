package org.example.bookstorebackend.dao.impl;

import org.example.bookstorebackend.common.PageResult;
import org.example.bookstorebackend.dao.BaseDao;
import org.example.bookstorebackend.dao.OrderDao;
import org.example.bookstorebackend.entity.Order;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.List;

@Repository
public class OrderDaoImpl extends BaseDao implements OrderDao {

    @Override
    public Integer addOrder(Order order) {
        String sql = """
                INSERT INTO customer_orders (customer_id, order_date, total_amount, shipping_address, 
                status, payment_status)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        // 捕获自增主键
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"order_id"});
            ps.setString(1, order.getUserId());
            ps.setObject(2, order.getOrderDate());
            ps.setBigDecimal(3, order.getTotalAmount());
            ps.setString(4, order.getShippingAddress());
            ps.setString(5, order.getStatus());
            ps.setBoolean(6, order.getPaymentStatus());
            return ps;
        }, keyHolder);
        return keyHolder.getKey().intValue();
    }

    @Override
    public PageResult<Order> findMyOrders(String userId, Integer pageNum, Integer pageSize, String status) {
        // 1. 构建SQL
        StringBuilder countSql = new StringBuilder("SELECT COUNT(*) FROM customer_orders WHERE customer_id = ?");
        StringBuilder listSql = new StringBuilder("SELECT * FROM customer_orders WHERE customer_id = ?");
        if (status != null && !status.isEmpty()) {
            countSql.append(" AND status = ?");
            listSql.append(" AND status = ?");
        }
        listSql.append(" ORDER BY order_date DESC LIMIT ?, ?");

        // 2. 绑定参数
        Object[] countParams = status != null ? new Object[]{userId, status} : new Object[]{userId};
        Object[] listParams;
        if (status != null) {
            listParams = new Object[]{userId, status, (pageNum - 1) * pageSize, pageSize};
        } else {
            listParams = new Object[]{userId, (pageNum - 1) * pageSize, pageSize};
        }

        // 3. 查询
        Long total = jdbcTemplate.queryForObject(countSql.toString(), Long.class, countParams);
        List<Order> list = jdbcTemplate.query(listSql.toString(), getRowMapper(Order.class), listParams);

        return new PageResult<>(list, total, pageNum, pageSize);
    }

    @Override
    public Order findOrderById(Integer orderId) {
        String sql = "SELECT * FROM customer_orders WHERE order_id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, getRowMapper(Order.class), orderId);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public void updateOrderStatus(Order order) {
        String sql = "UPDATE customer_orders SET status = ?, updated_at = ? WHERE order_id = ?";
        jdbcTemplate.update(sql, order.getStatus(), order.getUpdatedAt(), order.getOrderId());
    }

//    @Override
//    public void updateOrderReturnInfo(Order order) {
//        String sql = """
//                UPDATE customer_orders
//                SET status = ?, actual_return_date = ?, updated_at = ?
//                WHERE order_id = ?
//                """;
//        jdbcTemplate.update(sql,
//                order.getStatus(),
//                order.getActualReturnDate(),
//                order.getUpdatedAt(),
//                order.getOrderId()
//        )// }
}