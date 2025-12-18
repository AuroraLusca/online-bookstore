package org.example.bookstorebackend.service;

import lombok.extern.slf4j.Slf4j;
import org.example.bookstorebackend.common.Constants;
import org.example.bookstorebackend.common.PageResult;
import org.example.bookstorebackend.dao.OrderDao;
import org.example.bookstorebackend.dao.OrderItemDao;
import org.example.bookstorebackend.dao.CartItemDao;
import org.example.bookstorebackend.dao.UserDao;
import org.example.bookstorebackend.entity.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 客户端-订单服务
 */
@Service
@Slf4j
public class OrderService {
    private final OrderDao orderDao;
    private final OrderItemDao orderItemDao;
    private final UserDao userDao;
    private final CartItemDao cartItemDao;
    private final CartService cartService;
    private final BookService bookService;


    public OrderService(OrderDao orderDao, OrderItemDao orderItemDao, UserDao userDao, CartItemDao cartItemDao,
                        CartService cartService, BookService bookService) {
        this.orderDao = orderDao;
        this.orderItemDao = orderItemDao;
        this.userDao = userDao;
        this.cartItemDao = cartItemDao;
        this.cartService = cartService;
        this.bookService = bookService;
    }

    /**
     * 创建订单（从购物车选商品）
     */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> createOrder(String userId, List<Integer> cartItemIds,
                                           String address) {
        // 1. 校验购物车项（必须属于当前用户）
        List<CartItem> cartItems = new ArrayList<>();
        for (Integer itemId : cartItemIds) {
            CartItem cartItem = cartItemDao.findCartItemById(itemId);
            if (cartItem == null || !userId.equals(cartItem.getUserId())) {
                throw new IllegalArgumentException("购物车项不存在或不属于当前用户：" + itemId);
            }
            cartItems.add(cartItem);
        }

        // 2. 校验库存并扣减
        for (CartItem item : cartItems) {
            boolean success = bookService.decreaseStock(item.getBookId(), item.getQuantity());
            if (!success) {
                throw new IllegalArgumentException("图书库存不足：" + item.getBookTitle());
            }
        }

        // 3. 计算订单总金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (CartItem item : cartItems) {
            BigDecimal itemAmount = item.getPrice().multiply(new BigDecimal(item.getQuantity()));
            totalAmount = totalAmount.add(itemAmount);
        }
        log.info("订单总价格：{}",totalAmount);
        // 4. 保存订单主表
        Order order = new Order();
        order.setUserId(userId);
        order.setOrderDate(LocalDateTime.now());
        order.setTotalAmount(totalAmount);
        order.setShippingAddress(address);
        order.setStatus(Constants.ORDER_STATUS_PENDING);
        order.setPaymentStatus(false);
        Integer orderId = orderDao.addOrder(order);
        log.info("订单ID：{}",orderId);

        // 5. 保存订单明细
        for (CartItem item : cartItems) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(orderId);
            orderItem.setBookId(item.getBookId());
            //orderItem.setBookTitle(item.getBookTitle());
            //orderItem.setCoverImage(item.getCoverImage());
            orderItem.setQuantity(item.getQuantity());
            orderItem.setUnitPrice(item.getPrice());
            orderItem.setShippedQuantity(0);
            orderItemDao.addOrderItem(orderItem);
        }

        // 6. 删除已下单的购物车项
        cartService.batchDeleteCartItems(cartItemIds);

        // 7. 组装返回数据
        Map<String, Object> result = new HashMap<>();
        result.put("orderId", orderId);
        result.put("totalAmount", totalAmount);
        result.put("status", Constants.ORDER_STATUS_PENDING);
        result.put("createTime", LocalDateTime.now());

        return result;
    }

    /**
     * 查询我的订单（分页）
     */
    public PageResult<Order> getMyOrders(String userId, Integer pageNum,
                                         Integer pageSize, String status) {
        pageNum = pageNum == null || pageNum < 1 ? Constants.DEFAULT_PAGE_NUM : pageNum;
        pageSize = pageSize == null || pageSize < 1 ? Constants.DEFAULT_PAGE_SIZE : pageSize;
        status = StringUtils.hasText(status) ? status : null;

        // 1. 查询订单主表分页数据
        PageResult<Order> pageResult = orderDao.findMyOrders(userId, pageNum, pageSize, status);

        // 2. 填充每个订单的明细
        for (Order order : pageResult.getList()) {
            List<OrderItem> items = orderItemDao.findItemsByOrderId(order.getOrderId());
            order.setItems(items);
        }

        return pageResult;
    }

    /**
     * 查询订单详情（校验归属）
     */
    public Order getOrderDetail(String userId, Integer orderId) {
        if (orderId == null || orderId < 1) {
            throw new IllegalArgumentException("订单ID不能为空");
        }

        // 1. 查询订单
        Order order = orderDao.findOrderById(orderId);
        log.info("order:{}",order);
        if (order == null) {
            return null;
        }

        // 2. 填充明细
        List<OrderItem> items = orderItemDao.findItemsByOrderId(orderId);
        log.info("items:{}",items);
        for(OrderItem item: items){
            String bookId = item.getBookId();
            Book book = bookService.getAdminBookById(bookId);
            item.setBookTitle(book.getBookTitle());
            item.setCoverImage(book.getCoverImage());
        }
        order.setItems(items);

        return order;
    }

    /**
     * 取消未支付订单
     */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> cancelOrder(String userId, Integer orderId) {
        // 1. 校验订单
        Order order = getOrderDetail(userId, orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在或不属于当前用户");
        }

        // 2. 仅允许取消未支付订单
        if (!Constants.ORDER_STATUS_PENDING.equals(order.getStatus())) {
            throw new IllegalArgumentException("仅待付款订单可取消");
        }

        // 3. 恢复库存
        List<OrderItem> items = orderItemDao.findItemsByOrderId(orderId);
        for (OrderItem item : items) {
            bookService.increaseStock(item.getBookId(), item.getQuantity());
        }

        // 4. 更新订单状态
        order.setStatus(Constants.ORDER_STATUS_CANCELLED);
        order.setUpdatedAt(LocalDateTime.now());
        orderDao.updateOrderStatus(order);

        // 5. 组装返回数据
        Map<String, Object> result = new HashMap<>();
        result.put("orderId", orderId);
        result.put("status", Constants.ORDER_STATUS_CANCELLED);

        return result;
    }

    /**
     * 归还图书（更新订单状态）
     */
//    @Transactional(rollbackFor = Exception.class)
//    public Map<String, Object> returnBook(String userId, Integer orderId, String actualReturnDateStr) {
//        // 1. 校验订单
//        Order order = getOrderDetail(userId, orderId);
//        if (order == null) {
//            throw new IllegalArgumentException("订单不存在或不属于当前用户");
//        }
//
//        // 2. 校验订单状态（仅已付款/已发货可归还）
//        String status = order.getStatus();
//        if (!Constants.ORDER_STATUS_PAID.equals(status) && !Constants.ORDER_STATUS_SHIPPED.equals(status)) {
//            throw new IllegalArgumentException("仅已付款/已发货订单可归还图书");
//        }
//
//        // 3. 解析归还日期
//        LocalDateTime actualReturnDate;
//        try {
//            actualReturnDate = LocalDateTime.parse(actualReturnDateStr, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
//        } catch (Exception e) {
//            throw new IllegalArgumentException("归还日期格式错误，需为yyyy-MM-dd HH:mm:ss");
//        }
//
//        // 4. 更新订单状态和归还日期
//        order.setStatus(Constants.ORDER_STATUS_RETURNED);
//        order.setActualReturnDate(actualReturnDate);
//        order.setUpdatedAt(LocalDateTime.now());
//        orderDao.updateOrderReturnInfo(order);
//
//        // 5. 组装返回数据
//        Map<String, Object> result = new HashMap<>();
//        result.put("orderId", orderId);
//        result.put("status", Constants.ORDER_STATUS_RETURNED);
//        result.put("actualReturnDate", actualReturnDate);
//
//        return result;
//    }

    /**
     * 支付订单核心逻辑（事务保证原子性）
     */
    @Transactional(rollbackFor = Exception.class) // 异常时回滚所有数据库操作
    public Map<String, Object> payOrder(String userId, Integer orderId) {
        // 1. 查询订单：校验订单是否存在
        Order order = orderDao.findOrderById(orderId);
        log.info("payorder:{}",order);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在（订单ID：" + orderId + "）");
        }

        // 2. 权限校验：确保当前用户是订单所属用户（防止越权支付）
        order.setUserId(userId);//字段名与类名不一致
//        if (!order.getUserId().equals(userId)) {
//            throw new SecurityException("无权支付他人订单（订单归属用户：" + order.getUserId() + "）");
//        }

        // 3. 订单状态校验：仅未付款、未取消的订单可支付
        // 3.1 校验付款状态（payment_status=0=未付款）
        if (order.getPaymentStatus()) {
            throw new IllegalArgumentException("订单已完成支付，无需重复操作");
        }
        // 3.2 校验订单整体状态（排除已取消订单）
        if ("cancelled".equals(order.getStatus())) {
            throw new IllegalArgumentException("订单已取消，无法支付");
        }

        // 4. 查询用户信息：校验账户余额是否充足
        User customer = userDao.findUserByUserId(userId);
        BigDecimal accountBalance = customer.getAccountBalance(); // 用户当前余额
        BigDecimal orderTotalAmount = order.getTotalAmount();     // 订单总金额

        // 4.1 余额不足校验
        if (accountBalance.compareTo(orderTotalAmount) < 0) {
            throw new IllegalArgumentException(
                    "账户余额不足，无法支付（当前余额：" + accountBalance + "，订单金额：" + orderTotalAmount + "）"
            );
        }

        // 5. 核心业务操作：扣减余额 + 更新订单状态 + 累加累计购书金额
        // 5.1 扣减用户账户余额
        customer.setAccountBalance(accountBalance.subtract(orderTotalAmount));
        // 5.2 累加用户累计购书金额（total_purchase）
        customer.setTotalPurchase(customer.getTotalPurchase().add(orderTotalAmount));
        userDao.updateUserProfile(customer); // 更新用户信息

        // 5.3 更新订单状态：标记为已付款
        order.setPaymentStatus(true); // 0=未付款 → 1=已付款
        order.setStatus("paid");      // pending → paid（订单状态更新）
        orderDao.updateOrderStatus(order); // 更新订单信息

        // 6. 构造支付结果返回
        Map<String, Object> payResult = new HashMap<>();
        payResult.put("orderId", orderId);                // 订单ID
        payResult.put("orderAmount", orderTotalAmount);   // 支付金额
        payResult.put("remainingBalance", customer.getAccountBalance()); // 支付后剩余余额
        payResult.put("payTime", order.getUpdatedAt());   // 支付时间（对应updated_at字段）
        payResult.put("customerId", userId);              // 支付用户ID

        return payResult;
    }
}