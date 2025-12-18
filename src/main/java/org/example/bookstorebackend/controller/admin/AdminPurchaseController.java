package org.example.bookstorebackend.controller.admin;

import org.example.bookstorebackend.common.Constants;
import org.example.bookstorebackend.common.PageResult;
import org.example.bookstorebackend.common.Result;
import org.example.bookstorebackend.entity.Purchase;
import org.example.bookstorebackend.service.PurchaseService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 管理端-采购控制器（/api/v1/admin/purchases）
 */
@RestController
@RequestMapping("/api/v1/admin/purchases")
public class AdminPurchaseController {
    private final PurchaseService purchaseService;

    public AdminPurchaseController(PurchaseService purchaseService) {
        this.purchaseService = purchaseService;
    }

    /**
     * 创建采购单
     */
    @PostMapping
    public Result<Integer> createPurchase(@RequestBody Purchase purchase) {
        try {
            Integer purchaseId = purchaseService.createPurchase(purchase);
            return Result.success(purchaseId, "创建采购单成功，采购单ID：" + purchaseId);
        } catch (IllegalArgumentException e) {
            return Result.paramError(e.getMessage());
        } catch (Exception e) {
            return Result.error(Constants.SERVER_ERROR_CODE, "创建采购单失败：" + e.getMessage());
        }
    }

    /**
     * 查看采购单列表（分页）
     */
    @GetMapping
    public Result<PageResult<Purchase>> getPurchaseList(
            @RequestParam(required = false) Integer pageNum,
            @RequestParam(required = false) Integer pageSize,
            @RequestParam(required = false) String status) {
        try {
            pageNum = pageNum == null ? Constants.DEFAULT_PAGE_NUM : pageNum;
            pageSize = pageSize == null ? Constants.DEFAULT_PAGE_SIZE : pageSize;

            PageResult<Purchase> pageResult = purchaseService.getPurchaseList(pageNum, pageSize, status);
            return Result.success(pageResult);
        } catch (Exception e) {
            return Result.error(Constants.SERVER_ERROR_CODE, "查询采购单失败：" + e.getMessage());
        }
    }

    /**
     * 更新采购单状态
     */
    @PutMapping("/{purchaseId}/update")
    public Result<Void> confirmReceive(
            @PathVariable Integer purchaseId,
            @RequestBody Map<String, Object> params
    ) {
        try {
            purchaseService.confirmReceive(purchaseId, params);
            return Result.success(null, "采购单状态更新成功");
        } catch (IllegalArgumentException e) {
            return Result.paramError(e.getMessage());
        } catch (Exception e) {
            return Result.error(Constants.SERVER_ERROR_CODE, "确认采购单到货失败：" + e.getMessage());
        }
    }
}