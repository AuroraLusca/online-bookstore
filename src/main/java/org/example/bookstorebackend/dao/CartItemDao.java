package org.example.bookstorebackend.dao;

import org.example.bookstorebackend.entity.CartItem;

import java.util.List;

public interface CartItemDao {
    /**
     * 查询用户购物车列表
     */
    List<CartItem> findCartItemsByUserId(String userId);

    /**
     * 查询用户购物车中指定图书
     */
    CartItem findCartItem(String userId, String bookId);

    /**
     * 新增购物车项
     */
    void addCartItem(CartItem cartItem);

    /**
     * 更新购物车项数量
     */
    void updateCartItemQuantity(CartItem cartItem);

    /**
     * 根据ID查询购物车项
     */
    CartItem findCartItemById(Integer itemId);

    /**
     * 删除购物车项
     */
    void deleteCartItem(Integer itemId);

    /**
     * 批量删除购物车项
     */
    void batchDeleteCartItems(List<Integer> itemIds);
}