package org.example.bookstorebackend.service;

import org.example.bookstorebackend.common.Constants;
import org.example.bookstorebackend.dao.CartItemDao;
import org.example.bookstorebackend.dao.BookDao;
import org.example.bookstorebackend.entity.Book;
import org.example.bookstorebackend.entity.CartItem;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 客户端-购物车服务
 */
@Service
public class CartService {
    private final CartItemDao cartItemDao;
    private final BookDao bookDao;

    public CartService(CartItemDao cartItemDao, BookDao bookDao) {
        this.cartItemDao = cartItemDao;
        this.bookDao = bookDao;
    }

    /**
     * 查询用户购物车（含总金额）
     */
    public Map<String, Object> getCart(String userId) {
        if (!StringUtils.hasText(userId)) {
            throw new IllegalArgumentException("用户ID不能为空");
        }

        // 1. 查询购物车项列表
        List<CartItem> items = cartItemDao.findCartItemsByUserId(userId);

        // 2. 计算总金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (CartItem item : items) {
            BigDecimal itemAmount = item.getPrice().multiply(new BigDecimal(item.getQuantity()));
            totalAmount = totalAmount.add(itemAmount);
        }

        // 3. 组装返回数据
        Map<String, Object> cart = new HashMap<>();
        cart.put("items", items);
        cart.put("totalAmount", totalAmount);
        return cart;
    }

    /**
     * 添加商品到购物车
     */
    @Transactional(rollbackFor = Exception.class)
    public CartItem addCartItem(String userId, String bookId, Integer quantity) {
        // 1. 校验图书
        Book book = bookDao.findClientBookById(bookId);
        if (book == null) {
            throw new IllegalArgumentException("图书不存在或已下架");
        }

        // 2. 检查购物车中是否已有该商品
        CartItem existItem = cartItemDao.findCartItem(userId, bookId);
        if (existItem != null) {
            // 已有则更新数量
            existItem.setQuantity(existItem.getQuantity() + quantity);
            existItem.setUpdateTime(LocalDateTime.now());
            cartItemDao.updateCartItemQuantity(existItem);
            return existItem;
        }

        // 3. 新增购物车项
        CartItem cartItem = new CartItem();
        cartItem.setUserId(userId);
        cartItem.setBookId(bookId);
        cartItem.setBookTitle(book.getBookTitle());
        cartItem.setCoverImage(book.getCoverImage());
        cartItem.setPrice(book.getPrice());
        cartItem.setQuantity(quantity);
        cartItem.setCreateTime(LocalDateTime.now());
        cartItem.setUpdateTime(LocalDateTime.now());

        cartItemDao.addCartItem(cartItem);
        return cartItem;
    }

    /**
     * 更新购物车商品数量
     */
    @Transactional(rollbackFor = Exception.class)
    public CartItem updateCartItem(String userId, Integer itemId, Integer quantity) {
        if (itemId == null || itemId < 1) {
            throw new IllegalArgumentException("购物车项ID不能为空");
        }
        if (quantity < 1 || quantity > Constants.MAX_ORDER_QUANTITY) {
            throw new IllegalArgumentException("数量必须在1-" + Constants.MAX_ORDER_QUANTITY + "之间");
        }

        // 1. 校验购物车项存在
        CartItem cartItem = cartItemDao.findCartItemById(itemId);
        if (cartItem == null) {
            throw new IllegalArgumentException("购物车项不存在");
        }

        // 2. 更新数量
        cartItem.setQuantity(quantity);
        cartItem.setUpdateTime(LocalDateTime.now());
        cartItemDao.updateCartItemQuantity(cartItem);

        return cartItem;
    }

    /**
     * 删除购物车商品
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteCartItem(String userId, Integer itemId) {
        if (itemId == null || itemId < 1) {
            throw new IllegalArgumentException("购物车项ID不能为空");
        }
        if (cartItemDao.findCartItemById(itemId) == null) {
            throw new IllegalArgumentException("购物车项不存在");
        }

        cartItemDao.deleteCartItem(itemId);
    }

    /**
     * 批量删除购物车项（创建订单后调用）
     */
    @Transactional(rollbackFor = Exception.class)
    public void batchDeleteCartItems(List<Integer> itemIds) {
        if (itemIds == null || itemIds.isEmpty()) {
            return;
        }
        cartItemDao.batchDeleteCartItems(itemIds);
    }
}