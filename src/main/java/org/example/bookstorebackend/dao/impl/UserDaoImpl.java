package org.example.bookstorebackend.dao.impl;

import org.example.bookstorebackend.common.Constants;
import org.example.bookstorebackend.common.PageResult;
import org.example.bookstorebackend.dao.BaseDao;
import org.example.bookstorebackend.dao.UserDao;
import org.example.bookstorebackend.entity.User;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class UserDaoImpl extends BaseDao implements UserDao {

    @Override
    public User findUserByUserId(String userId) {
        // 核心：给customer_id加别名userId，其他下划线字段也可按需加别名
        String sql = "SELECT " +
                "customer_id AS userId, " +          // 数据库customer_id → 实体userId
                "password, " +                      // 字段名一致，无需别名
                "name, " +                          // 字段名一致，无需别名
                "address, " +                       // 字段名一致，无需别名
                "email, " +                         // 字段名一致，无需别名
                "phone, " +                         // 字段名一致，无需别名
                "account_balance AS accountBalance, " + // 数据库account_balance → 实体accountBalance
                "credit_rating AS creditRating, " +     // 数据库credit_rating → 实体creditRating
                "credit_limit AS creditLimit, " +       // 补充：数据库credit_limit → 实体creditLimit
                "total_purchase AS totalPurchase, " +   // 补充：数据库total_purchase → 实体totalPurchase
                "register_time AS registerTime, " +     // 补充：数据库register_time → 实体registerTime
                "role, " +                           // 字段名一致，无需别名
                "status " +                          // 字段名一致，无需别名
                "FROM customers WHERE customer_id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, getRowMapper(User.class), userId);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public void addUser(User user) {
        String sql = """
                INSERT INTO customers (customer_id, password, name, address, email, phone, 
                account_balance, credit_rating, credit_limit, total_purchase, register_time, role, status)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), ?, ?)
                """;
        jdbcTemplate.update(sql,
                user.getUserId(),
                user.getPassword(),
                user.getName(),
                user.getAddress(),
                user.getEmail(),
                user.getPhone(),
                user.getAccountBalance() == null ? 0 : user.getAccountBalance(),
                user.getCreditRating() == null ? 1 : user.getCreditRating(),
                user.getCreditLimit() == null ? 0 : user.getCreditLimit(),
                user.getTotalPurchase() == null ? 0 : user.getTotalPurchase(),
                user.getRole() == null ? Constants.ROLE_USER : user.getRole(),
                user.getStatus() == null ? Constants.USER_STATUS_ENABLED : user.getStatus()
        );
    }

    @Override
    public void updateUserProfile(User user) {
        String sql = """
                UPDATE customers 
                SET name = ?, 
                    email = ?, 
                    phone = ?, 
                    address = ?, 
                    credit_rating = ?, 
                    credit_limit = ?, 
                    account_balance = ?,
                    total_purchase = ?,
                    role = ?, 
                    status = ? 
                WHERE customer_id = ?
                """;
        jdbcTemplate.update(sql,
                user.getName(),
                user.getEmail(),
                user.getPhone(),
                user.getAddress(),
                user.getCreditRating(),
                user.getCreditLimit(),
                user.getAccountBalance(),
                user.getTotalPurchase(),
                user.getRole(),
                user.getStatus(),
                user.getUserId()
        );
    }

    @Override
    public PageResult<User> findUserList(Integer pageNum, Integer pageSize, String keyword, String status) {
        // 1. 构建查询条件
        StringBuilder countSql = new StringBuilder("SELECT COUNT(*) FROM customers WHERE 1=1");
        StringBuilder listSql = new StringBuilder("SELECT * FROM customers WHERE 1=1");
        // 关键字模糊查询（用户名/姓名/邮箱）
        if (keyword != null && !keyword.isEmpty()) {
            countSql.append(" AND (customer_id LIKE ? OR name LIKE ? OR email LIKE ?)");
            listSql.append(" AND (customer_id LIKE ? OR name LIKE ? OR email LIKE ?)");
        }
        // 状态筛选
        if (status != null && !status.isEmpty()) {
            countSql.append(" AND status = ?");
            listSql.append(" AND status = ?");
        }
        // 分页
        listSql.append(" LIMIT ?, ?");

        // 2. 绑定参数
        int paramIndex = 0;
        Object[] countParams = new Object[]{};
        Object[] listParams = new Object[]{};
        if (keyword != null && !keyword.isEmpty()) {
            String likeKeyword = "%" + keyword + "%";
            countParams = new Object[]{likeKeyword, likeKeyword, likeKeyword};
            if (status != null && !status.isEmpty()) {
                countParams = new Object[]{likeKeyword, likeKeyword, likeKeyword, status};
                listParams = new Object[]{likeKeyword, likeKeyword, likeKeyword, status, (pageNum - 1) * pageSize, pageSize};
            } else {
                listParams = new Object[]{likeKeyword, likeKeyword, likeKeyword, (pageNum - 1) * pageSize, pageSize};
            }
        } else if (status != null && !status.isEmpty()) {
            countParams = new Object[]{status};
            listParams = new Object[]{status, (pageNum - 1) * pageSize, pageSize};
        } else {
            listParams = new Object[]{(pageNum - 1) * pageSize, pageSize};
        }

        // 3. 查询总条数
        Long total = jdbcTemplate.queryForObject(countSql.toString(), Long.class, countParams);
        // 4. 查询分页列表
        List<User> list = jdbcTemplate.query(listSql.toString(), getRowMapper(User.class), listParams);

        return new PageResult<>(list, total, pageNum, pageSize);
    }

    @Override
    public void updateUserStatus(String userId, String status) {
        String sql = "UPDATE customers SET status = ? WHERE customer_id = ?";
        jdbcTemplate.update(sql, status, userId);
    }
}