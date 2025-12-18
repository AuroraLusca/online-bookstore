package org.example.bookstorebackend.controller.client;

import org.example.bookstorebackend.common.Constants;
import org.example.bookstorebackend.common.Result;
import org.example.bookstorebackend.entity.CartItem;
import org.example.bookstorebackend.service.CartService;
import org.example.bookstorebackend.util.JwtUtil;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 客户端-购物车控制器（/api/v1/client/cart）
 */
@RestController
@RequestMapping("/api/v1/client/cart")
public class CartController {
    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    /**
     * 查看购物车
     */
    @GetMapping
    public Result<Map<String, Object>> getCart(
            @RequestHeader("Authorization") String authHeader) {
        try {
            // 解析Token获取用户ID
            String token = authHeader.replace("Bearer ", "");
            String userId = JwtUtil.getUserIdFromToken(token);

            Map<String, Object> cart = cartService.getCart(userId);
            return Result.success(cart);
        } catch (Exception e) {
            return Result.error(Constants.SERVER_ERROR_CODE, "查询购物车失败：" + e.getMessage());
        }
    }

    /**
     * 添加商品到购物车
     */
    @PostMapping("/items")
    public Result<CartItem> addCartItem(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody Map<String, Object> params) {
        try {
            // 解析Token
            String token = authHeader.replace("Bearer ", "");
            String userId = JwtUtil.getUserIdFromToken(token);

            // 提取参数
            String bookId = (String) params.get("bookId");
            Integer quantity = (Integer) params.get("quantity");

            // 参数校验
            if (bookId == null || bookId.isEmpty()) {
                return Result.paramError("图书ID不能为空");
            }
            if (quantity == null || quantity < 1 || quantity > Constants.MAX_ORDER_QUANTITY) {
                return Result.paramError("数量必须在1-" + Constants.MAX_ORDER_QUANTITY + "之间");
            }

            CartItem cartItem = cartService.addCartItem(userId, bookId, quantity);
            return Result.success(cartItem, "添加购物车成功");
        } catch (IllegalArgumentException e) {
            return Result.paramError(e.getMessage());
        } catch (Exception e) {
            return Result.error(Constants.SERVER_ERROR_CODE, "添加购物车失败：" + e.getMessage());
        }
    }

    /**
     * 更新购物车商品数量
     */
    @PutMapping("/items/{itemId}")
    public Result<CartItem> updateCartItem(
            @RequestHeader("Authorization") String authHeader, // 新增：获取Token
            @PathVariable Integer itemId,
            @RequestBody Map<String, Integer> params) {
        try {
            // 1. 解析Token获取用户ID（和添加/查询逻辑一致）
            String token = authHeader.replace("Bearer ", "");
            String userId = JwtUtil.getUserIdFromToken(token);

            Integer quantity = params.get("quantity");
            if (quantity == null || quantity < 1 || quantity > Constants.MAX_ORDER_QUANTITY) {
                return Result.paramError("数量必须在1-" + Constants.MAX_ORDER_QUANTITY + "之间");
            }

            CartItem cartItem = cartService.updateCartItem(userId, itemId, quantity);
            return Result.success(cartItem, "更新购物车数量成功");
        } catch (IllegalArgumentException e) {
            return Result.paramError(e.getMessage());
        } catch (Exception e) {
            return Result.error(Constants.SERVER_ERROR_CODE, "更新购物车失败：" + e.getMessage());
        }
    }

    /**
     * 删除购物车商品
     */
    @DeleteMapping("/items/{itemId}")
    public Result<Map<String, Boolean>> deleteCartItem(
            @RequestHeader("Authorization") String authHeader, // 新增：获取Token
            @PathVariable Integer itemId) {
        try {
            // 1. 解析Token获取用户ID
            String token = authHeader.replace("Bearer ", "");
            String userId = JwtUtil.getUserIdFromToken(token);

            cartService.deleteCartItem(userId, itemId);
            Map<String, Boolean> data = Map.of("success", true);
            return Result.success(data, "删除购物车商品成功");
        } catch (IllegalArgumentException e) {
            return Result.paramError(e.getMessage());
        } catch (Exception e) {
            return Result.error(Constants.SERVER_ERROR_CODE, "删除购物车商品失败：" + e.getMessage());
        }
    }
}