package org.example.bookstorebackend.service;

import org.example.bookstorebackend.common.Constants;
import org.example.bookstorebackend.common.PageResult;
import org.example.bookstorebackend.dao.BookDao;
import org.example.bookstorebackend.dao.PurchaseDao;
import org.example.bookstorebackend.dao.PurchaseItemDao;
import org.example.bookstorebackend.entity.Book;
import org.example.bookstorebackend.entity.Purchase;
import org.example.bookstorebackend.entity.PurchaseItem;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 管理端-采购单服务
 */
@Service
public class PurchaseService {
    private final PurchaseDao purchaseDao;
    private final PurchaseItemDao purchaseItemDao;
    private final BookDao bookDao;
    private final BookService bookService;

    public PurchaseService(PurchaseDao purchaseDao, PurchaseItemDao purchaseItemDao, BookDao bookDao, BookService bookService) {
        this.purchaseDao = purchaseDao;
        this.purchaseItemDao = purchaseItemDao;
        this.bookDao = bookDao;
        this.bookService = bookService;
    }

    /**
     * 创建采购单（主表+明细）
     */
    @Transactional(rollbackFor = Exception.class)
    public Integer createPurchase(Purchase purchase) {
        // 1. 参数校验
        if (purchase.getSupplierId() == null || purchase.getSupplierId() < 1) {
            throw new IllegalArgumentException("供应商ID不能为空");
        }
        if (purchase.getItems() == null || purchase.getItems().isEmpty()) {
            throw new IllegalArgumentException("采购明细不能为空");
        }

        // 2. 计算总金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (PurchaseItem item : purchase.getItems()) {
            if (!StringUtils.hasText(item.getBookId())) {
                throw new IllegalArgumentException("采购明细中图书ID不能为空");
            }
            if (item.getQuantity() == null || item.getQuantity() < 1) {
                throw new IllegalArgumentException("采购数量必须大于0：" + item.getBookId());
            }
            if (item.getUnitPrice() == null || item.getUnitPrice().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("采购单价必须大于0：" + item.getBookId());
            }

            // 累加明细金额
            BigDecimal itemAmount = item.getUnitPrice().multiply(new BigDecimal(item.getQuantity()));
            totalAmount = totalAmount.add(itemAmount);
        }

        // 3. 保存采购单主表
        purchase.setOrderDate(LocalDateTime.now());
        purchase.setTotalAmount(totalAmount);
        purchase.setStatus(Constants.PURCHASE_STATUS_PENDING);
        purchase.setUpdateTime(LocalDateTime.now());
        Integer purchaseId = purchaseDao.addPurchase(purchase);

        // 4. 保存采购明细
        for (PurchaseItem item : purchase.getItems()) {
            item.setOrderId(purchaseId);
            purchaseItemDao.addPurchaseItem(item);
        }

        return purchaseId;
    }

    /**
     * 分页查询采购单列表
     */
    public PageResult<Purchase> getPurchaseList(Integer pageNum, Integer pageSize, String status) {
        pageNum = pageNum == null || pageNum < 1 ? Constants.DEFAULT_PAGE_NUM : pageNum;
        pageSize = pageSize == null || pageSize < 1 ? Constants.DEFAULT_PAGE_SIZE : pageSize;
        status = StringUtils.hasText(status) ? status : null;

        // 1. 查询主表分页数据
        PageResult<Purchase> pageResult = purchaseDao.findPurchaseList(pageNum, pageSize, status);

        // 2. 填充每个采购单的明细
        for (Purchase purchase : pageResult.getList()) {
            List<PurchaseItem> items = purchaseItemDao.findItemsByPurchaseId(purchase.getPurchaseId());
            for(PurchaseItem item : items){
                Book book = bookDao.findBookById(item.getBookId());
                item.setBookTitle(book.getBookTitle());
            }
            purchase.setItems(items);
        }

        return pageResult;
    }

    /**
     * 确认采购单到货（更新状态+增加图书库存）
     */
    @Transactional(rollbackFor = Exception.class)
    public void confirmReceive(Integer purchaseId, Map<String, Object> params) {
        // 1. 校验采购单
        Purchase purchase = purchaseDao.findPurchaseById(purchaseId);
        if (purchase == null) {
            throw new IllegalArgumentException("采购单不存在");
        }
        if (!Constants.PURCHASE_STATUS_PENDING.equals(purchase.getStatus())) {
            throw new IllegalArgumentException("仅待收货的采购单可确认到货");
        }

        // 2. 提取到货明细
        //List<Map<String, Object>> items = (List<Map<String, Object>>) params.get("items");
        Integer status = (Integer) params.get("status");
//        if (status == 1 && (items == null || items.isEmpty())) {
//            throw new IllegalArgumentException("到货明细不能为空");
//        }
        String remark = (String) params.get("remark");
        // 3. 更新采购单状态+收货时间
        if(status == 1){
            purchase.setStatus(Constants.PURCHASE_STATUS_RECEIVED);
        }else {
            purchase.setStatus(Constants.PURCHASE_STATUS_CANCELLED);
        }
        purchase.setReceiveDate(LocalDateTime.now());
        purchase.setUpdateTime(LocalDateTime.now());
        purchase.setRemark(remark);
        purchaseDao.updatePurchaseStatus(purchase);

        // 查找采购明细
        List<PurchaseItem> itemList = purchaseItemDao.findItemsByPurchaseId(purchaseId);
        // 4. 增加图书库存
        for (PurchaseItem item : itemList) {
//            String bookId = (String) item.get("bookId");
//            Integer actualQuantity = (Integer) item.get("actualQuantity");

//            if (!StringUtils.hasText(bookId) || actualQuantity == null || actualQuantity < 1) {
//                throw new IllegalArgumentException("到货明细参数非法：" + item);
//            }

            if(status == 1) {
                bookService.increaseStock(item.getBookId(), item.getQuantity());
            }
            // 可选：更新采购明细的备注
            purchaseItemDao.updateRemark(remark,item.getBookId(),purchaseId);
        }
    }
}