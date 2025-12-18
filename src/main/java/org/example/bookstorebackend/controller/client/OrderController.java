package org.example.bookstorebackend.controller.client;

import lombok.extern.slf4j.Slf4j;
import org.example.bookstorebackend.common.Constants;
import org.example.bookstorebackend.common.PageResult;
import org.example.bookstorebackend.common.Result;
import org.example.bookstorebackend.entity.Order;
import org.example.bookstorebackend.service.OrderService;
import org.example.bookstorebackend.util.JwtUtil;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 客户端-订单控制器（/api/v1/client/orders）
 */
@RestController
@RequestMapping("/api/v1/client/orders")
@Slf4j
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * 创建订单（借书）
     */
    @PostMapping
    public Result<Map<String, Object>> createOrder(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody Map<String, Object> params) {
        try {
            // 1. 解析Token获取用户ID
            String token = authHeader.replace("Bearer ", "");
            String userId = JwtUtil.getUserIdFromToken(token);

            // 2. 提取参数
            List<Integer> cartItemIds = (List<Integer>) params.get("cartItemIds");
            String address = (String) params.get("address");
            //Integer borrowDays = (Integer) params.get("borrowDays");

            // 3. 参数校验
            if (cartItemIds == null || cartItemIds.isEmpty()) {
                return Result.paramError("请选择购物车商品");
            }
            if (address == null || address.isEmpty()) {
                return Result.paramError("发货地址不能为空");
            }
//            if (borrowDays == null || borrowDays < Constants.MIN_BORROW_DAYS || borrowDays > Constants.MAX_BORROW_DAYS) {
//                return Result.paramError("借书天数必须在" + Constants.MIN_BORROW_DAYS + "-" + Constants.MAX_BORROW_DAYS + "天之间");
//            }

            // 4. 创建订单
            Map<String, Object> orderInfo = orderService.createOrder(userId, cartItemIds, address);
            return Result.success(orderInfo, "创建订单成功");
        } catch (IllegalArgumentException e) {
            return Result.paramError(e.getMessage());
        } catch (Exception e) {
            return Result.error(Constants.SERVER_ERROR_CODE, "创建订单失败：" + e.getMessage());
        }
    }

    /**
     * 查看我的订单（分页）
     */
    @GetMapping
    public Result<PageResult<Order>> getMyOrders(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam(required = false) Integer pageNum,
            @RequestParam(required = false) Integer pageSize,
            @RequestParam(required = false) String status) {
        try {
            // 解析Token
            String token = authHeader.replace("Bearer ", "");
            String userId = JwtUtil.getUserIdFromToken(token);

            // 默认分页参数
            pageNum = pageNum == null ? Constants.DEFAULT_PAGE_NUM : pageNum;
            pageSize = pageSize == null ? Constants.DEFAULT_PAGE_SIZE : pageSize;

            PageResult<Order> pageResult = orderService.getMyOrders(userId, pageNum, pageSize, status);
            return Result.success(pageResult);
        } catch (Exception e) {
            return Result.error(Constants.SERVER_ERROR_CODE, "查询订单失败：" + e.getMessage());
        }
    }

    /**
     * 查看订单详情
     */
    @GetMapping("/{orderId}")
    public Result<Order> getOrderDetail(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Integer orderId) {
        try {
            // 解析Token
            String token = authHeader.replace("Bearer ", "");
            String userId = JwtUtil.getUserIdFromToken(token);
            log.info("orderId:{}",orderId);
            // 查询订单（校验订单归属）
            Order order = orderService.getOrderDetail(userId, orderId);
            if (order == null) {
                return Result.notFound("订单");
            }
            return Result.success(order);
        } catch (Exception e) {
            return Result.error(Constants.SERVER_ERROR_CODE, "查询订单详情失败：" + e.getMessage());
        }
    }

    /**
     * 取消未支付订单
     */
    @PostMapping("/{orderId}/cancel")
    public Result<Map<String, Object>> cancelOrder(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Integer orderId) {
        try {
            String token = authHeader.replace("Bearer ", "");
            String userId = JwtUtil.getUserIdFromToken(token);

            Map<String, Object> result = orderService.cancelOrder(userId, orderId);
            return Result.success(result, "取消订单成功");
        } catch (IllegalArgumentException e) {
            return Result.paramError(e.getMessage());
        } catch (Exception e) {
            return Result.error(Constants.SERVER_ERROR_CODE, "取消订单失败：" + e.getMessage());
        }
    }

    /**
     * 归还图书-------错误
     */
//    @PostMapping("/{orderId}/return")
//    public Result<Map<String, Object>> returnBook(
//            @RequestHeader("Authorization") String authHeader,
//            @PathVariable Integer orderId,
//            @RequestBody Map<String, String> params) {
//        try {
//            String token = authHeader.replace("Bearer ", "");
//            String userId = JwtUtil.getUserIdFromToken(token);
//
//            String actualReturnDate = params.get("actualReturnDate");
//            if (actualReturnDate == null || actualReturnDate.isEmpty()) {
//                return Result.paramError("实际归还日期不能为空");
//            }
//
//            Map<String, Object> result = orderService.returnBook(userId, orderId, actualReturnDate);
//            return Result.success(result, "归还图书成功");
//        } catch (IllegalArgumentException e) {
//            return Result.paramError(e.getMessage());
//        } catch (Exception e) {
//            return Result.error(Constants.SERVER_ERROR_CODE, "归还图书失败：" + e.getMessage());
//        }
//    }

    /**
     * 支付订单接口
     * @param orderId 订单ID（路径变量）
     * @param authHeader 请求头中的JWT Token（Bearer + Token）
     * @param params 请求体（可选：支付金额，用于二次校验）
     * @return 支付结果
     */
    @PostMapping("/{orderId}/pay")
    public Result<Map<String, Object>> payOrder(
            @PathVariable Integer orderId,
            @RequestHeader("Authorization") String authHeader) {
        try {
            // 1. 解析Token获取用户ID（校验登录状态）
            String token = authHeader.replace("Bearer ", "");
            String userId = JwtUtil.getUserIdFromToken(token);

            // 2. 提取并校验支付金额（可选，防止前端传错）
//            BigDecimal payAmount = null;
//            if (params != null && params.get("payAmount") != null) {
//                try {
//                    payAmount = new BigDecimal(params.get("payAmount").toString());
//                    if (payAmount.compareTo(BigDecimal.ZERO) <= 0) {
//                        return Result.paramError("支付金额必须大于0");
//                    }
//                } catch (NumberFormatException e) {
//                    return Result.paramError("支付金额格式错误（需为数字）");
//                }
//            }

            // 3. 调用Service完成支付（包含核心业务校验）
            Map<String, Object> payResult = orderService.payOrder(userId, orderId);

            // 4. 返回支付成功结果
            return Result.success(payResult, "订单支付成功");

        } catch (IllegalArgumentException e) {
            // 参数错误/业务规则错误（如订单已支付、余额不足）
            return Result.paramError(e.getMessage());
        } catch (SecurityException e) {
            // 越权支付（非本人订单）
            return Result.error(Constants.FORBIDDEN_CODE, e.getMessage());
        } catch (Exception e) {
            // 系统异常（如数据库错误）
            return Result.error(Constants.SERVER_ERROR_CODE, "支付订单失败：" + e.getMessage());
        }
    }
}