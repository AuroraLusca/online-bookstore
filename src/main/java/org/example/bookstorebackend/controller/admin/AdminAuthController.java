package org.example.bookstorebackend.controller.admin;

import org.example.bookstorebackend.common.Constants;
import org.example.bookstorebackend.common.Result;
import org.example.bookstorebackend.entity.User;
import org.example.bookstorebackend.service.AdminUserService;
import org.example.bookstorebackend.util.JwtUtil;
import org.example.bookstorebackend.util.PasswordUtil;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 管理端-认证控制器（/api/v1/admin/auth）
 */
@RestController
@RequestMapping("/api/v1/admin/auth")
public class AdminAuthController {
    private final AdminUserService adminUserService;

    public AdminAuthController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    /**
     * 管理员登录
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> params) {
        try {
            // 1. 参数提取与校验
            String username = params.get("username");
            String password = params.get("password");
            if (username == null || username.isEmpty() || password == null || password.isEmpty()) {
                return Result.paramError("用户名/密码不能为空");
            }

            // 2. 查询管理员信息
            User admin = adminUserService.getAdminByUsername(username);
            if (admin == null) {
                return Result.paramError("管理员不存在");
            }

            // 3. 密码验证
            if (!PasswordUtil.matchPassword(password, admin.getPassword())) {
                return Result.paramError("密码错误");
            }

            // 4. 生成JWT令牌
            String token = JwtUtil.generateToken(admin);

            // 5. 组装返回数据
            Map<String, Object> data = new HashMap<>();
            data.put("adminId", admin.getUserId());
            data.put("username", admin.getName());
            data.put("role", Constants.ROLE_ADMIN);
            data.put("token", token);

            return Result.success(data, "登录成功");
        } catch (IllegalArgumentException e) {
            return Result.paramError(e.getMessage());
        } catch (Exception e) {
            return Result.error(Constants.SERVER_ERROR_CODE, "登录失败：" + e.getMessage());
        }
    }

    /**
     * 获取管理员信息
     */
    @GetMapping("/profile")
    public Result<User> getAdminProfile(@RequestHeader("Authorization") String authHeader) {
        try {
            // 1. 解析Token获取管理员ID
            String token = authHeader.replace("Bearer ", "");
            String adminId = JwtUtil.getUserIdFromToken(token);

            // 2. 查询管理员信息
            User admin = adminUserService.getAdminByUserId(adminId);
            if (admin == null) {
                return Result.notFound("管理员");
            }

            // 3. 脱敏（隐藏密码）
            admin.setPassword(null);
            return Result.success(admin);
        } catch (Exception e) {
            return Result.error(Constants.SERVER_ERROR_CODE, "获取管理员信息失败：" + e.getMessage());
        }
    }
}