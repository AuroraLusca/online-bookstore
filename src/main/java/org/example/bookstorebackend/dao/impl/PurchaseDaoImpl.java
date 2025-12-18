package org.example.bookstorebackend.dao.impl;

import org.example.bookstorebackend.common.PageResult;
import org.example.bookstorebackend.dao.BaseDao;
import org.example.bookstorebackend.dao.PurchaseDao;
import org.example.bookstorebackend.entity.Purchase;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.List;

@Repository
public class PurchaseDaoImpl extends BaseDao implements PurchaseDao {

    @Override
    public Integer addPurchase(Purchase purchase) {
        String sql = """
                INSERT INTO purchase_orders (supplier_id, order_date, total_amount, 
                status, receive_date, remark, update_time)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"order_id"});
            ps.setInt(1, purchase.getSupplierId());
            ps.setObject(2, purchase.getOrderDate());
            ps.setBigDecimal(3, purchase.getTotalAmount());
            ps.setString(4, purchase.getStatus());
            ps.setObject(5, purchase.getReceiveDate());
            ps.setString(6, purchase.getRemark());
            ps.setObject(7, purchase.getUpdateTime());
            return ps;
        }, keyHolder);
        return keyHolder.getKey().intValue();
    }

    @Override
    public PageResult<Purchase> findPurchaseList(Integer pageNum, Integer pageSize, String status) {
        // 1. 构建SQL
        StringBuilder countSql = new StringBuilder("SELECT COUNT(*) FROM purchase_orders WHERE 1=1");
        StringBuilder listSql = new StringBuilder("SELECT order_id as purchaseId, supplier_id, order_date, total_amount, status, remark, receive_date, update_time FROM purchase_orders WHERE 1=1");
        if (status != null && !status.isEmpty()) {
            countSql.append(" AND status = ?");
            listSql.append(" AND status = ?");
        }
        listSql.append(" ORDER BY order_date DESC LIMIT ?, ?");

        // 2. 绑定参数
        Object[] countParams = status != null ? new Object[]{status} : new Object[]{};
        Object[] listParams;
        if (status != null) {
            listParams = new Object[]{status, (pageNum - 1) * pageSize, pageSize};
        } else {
            listParams = new Object[]{(pageNum - 1) * pageSize, pageSize};
        }

        // 3. 查询
        Long total = jdbcTemplate.queryForObject(countSql.toString(), Long.class, countParams);
        List<Purchase> list = jdbcTemplate.query(listSql.toString(), getRowMapper(Purchase.class), listParams);

        return new PageResult<>(list, total, pageNum, pageSize);
    }

    @Override
    public Purchase findPurchaseById(Integer purchaseId) {
        String sql = "SELECT  order_id as purchaseId, supplier_id, order_date, total_amount, status, remark, receive_date, update_time FROM purchase_orders WHERE order_id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, getRowMapper(Purchase.class), purchaseId);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public void updatePurchaseStatus(Purchase purchase) {
        String sql = """
                UPDATE purchase_orders 
                SET status = ?, receive_date = ?, update_time = ? ,remark = ?
                WHERE order_id = ?
                """;
        jdbcTemplate.update(sql,
                purchase.getStatus(),
                purchase.getReceiveDate(),
                purchase.getUpdateTime(),
                purchase.getRemark(),
                purchase.getPurchaseId()
        );
    }
}