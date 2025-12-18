package org.example.bookstorebackend.dao.impl;

import org.example.bookstorebackend.dao.BaseDao;
import org.example.bookstorebackend.dao.CartItemDao;
import org.example.bookstorebackend.entity.CartItem;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class CartItemDaoImpl extends BaseDao implements CartItemDao {

    @Override
    public List<CartItem> findCartItemsByUserId(String userId) {
        String sql = "SELECT * FROM cart_items WHERE user_id = ? ORDER BY create_time DESC";
        return jdbcTemplate.query(sql, getRowMapper(CartItem.class), userId);
    }

    @Override
    public CartItem findCartItem(String userId, String bookId) {
        String sql = "SELECT * FROM cart_items WHERE user_id = ? AND book_id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, getRowMapper(CartItem.class), userId, bookId);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public void addCartItem(CartItem cartItem) {
        String sql = """
                INSERT INTO cart_items (user_id, book_id, book_title, cover_image, price, quantity, create_time, update_time)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        jdbcTemplate.update(sql,
                cartItem.getUserId(),
                cartItem.getBookId(),
                cartItem.getBookTitle(),
                cartItem.getCoverImage(),
                cartItem.getPrice(),
                cartItem.getQuantity(),
                cartItem.getCreateTime(),
                cartItem.getUpdateTime()
        );
    }

    @Override
    public void updateCartItemQuantity(CartItem cartItem) {
        String sql = "UPDATE cart_items SET quantity = ?, update_time = ? WHERE id = ?";
        jdbcTemplate.update(sql, cartItem.getQuantity(), cartItem.getUpdateTime(), cartItem.getId());
    }

    @Override
    public CartItem findCartItemById(Integer itemId) {
        String sql = "SELECT * FROM cart_items WHERE id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, getRowMapper(CartItem.class), itemId);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public void deleteCartItem(Integer itemId) {
        String sql = "DELETE FROM cart_items WHERE id = ?";
        jdbcTemplate.update(sql, itemId);
    }

    @Override
    public void batchDeleteCartItems(List<Integer> itemIds) {
        if (itemIds.isEmpty()) return;
        // 构建IN条件
        StringBuilder sql = new StringBuilder("DELETE FROM cart_items WHERE id IN (");
        for (int i = 0; i < itemIds.size(); i++) {
            sql.append("?");
            if (i < itemIds.size() - 1) sql.append(",");
        }
        sql.append(")");
        // 绑定参数
        jdbcTemplate.update(sql.toString(), itemIds.toArray());
    }
}