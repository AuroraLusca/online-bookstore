package org.example.bookstorebackend.controller.admin;

import org.example.bookstorebackend.common.Constants;
import org.example.bookstorebackend.common.PageResult;
import org.example.bookstorebackend.common.Result;
import org.example.bookstorebackend.entity.User;
import org.example.bookstorebackend.service.UserService; // 改为注入UserService，而非AdminUserService
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/users")
public class AdminUserController {
    private final UserService userService;

    // 构造器注入（必须public）
    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    // 以下方法保持不变，确保调用的是UserService的方法
    @GetMapping
    public Result<PageResult<User>> getUserList(
            @RequestParam(required = false) Integer pageNum,
            @RequestParam(required = false) Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status) {
        try {
            pageNum = pageNum == null ? Constants.DEFAULT_PAGE_NUM : pageNum;
            pageSize = pageSize == null ? Constants.DEFAULT_PAGE_SIZE : pageSize;

            PageResult<User> pageResult = userService.getUserList(pageNum, pageSize, keyword, status);
            return Result.success(pageResult);
        } catch (Exception e) {
            return Result.error(Constants.SERVER_ERROR_CODE, "查询用户失败：" + e.getMessage());
        }
    }

    @GetMapping("/{userId}")
    public Result<User> getUserDetail(@PathVariable String userId) {
        try {
            User user = userService.getUserById(userId);
            if (user == null) {
                return Result.notFound("用户");
            }
            user.setPassword(null);
            return Result.success(user);
        } catch (Exception e) {
            return Result.error(Constants.SERVER_ERROR_CODE, "查询用户详情失败：" + e.getMessage());
        }
    }

    @PutMapping("/{userId}/status")
    public Result<Void> updateUserStatus(
            @PathVariable String userId,
            @RequestBody Map<String, String> params) {
        try {
            String status = params.get("status");
            if (!Constants.USER_STATUS_ENABLED.equals(status) && !Constants.USER_STATUS_DISABLED.equals(status)) {
                return Result.paramError("状态只能是ENABLED或DISABLED");
            }
            userService.updateUserStatus(userId, status);
            return Result.success(null, "用户状态更新为：" + status);
        } catch (IllegalArgumentException e) {
            return Result.paramError(e.getMessage());
        } catch (Exception e) {
            return Result.error(Constants.SERVER_ERROR_CODE, "更新用户状态失败：" + e.getMessage());
        }
    }
}