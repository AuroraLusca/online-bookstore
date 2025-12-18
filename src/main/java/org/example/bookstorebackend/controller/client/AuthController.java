package org.example.bookstorebackend.controller.client;

import lombok.extern.slf4j.Slf4j;
import org.example.bookstorebackend.common.Constants;
import org.example.bookstorebackend.common.Result;
import org.example.bookstorebackend.entity.User;
import org.example.bookstorebackend.service.UserService;
import org.example.bookstorebackend.util.JwtUtil;
import org.example.bookstorebackend.util.PasswordUtil;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 客户端-认证控制器（/api/v1/client/auth）
 */
@RestController
@RequestMapping("/api/v1/client/auth")
@Slf4j
public class AuthController {
    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<Map<String, Object>> register(@RequestBody User user) {
        try {
            // 1. 核心参数校验
            if (user.getUserId() == null || user.getUserId().isEmpty()) {
                return Result.paramError("用户名不能为空");
            }
            if (user.getPassword() == null || user.getPassword().isEmpty()) {
                return Result.paramError("密码不能为空");
            }
            if (user.getEmail() == null || user.getEmail().isEmpty()) {
                return Result.paramError("邮箱不能为空");
            }

            // 2. 注册用户
            String userId = userService.register(user);
            log.info("用户注册成功！userId: {}, 用户名: {}, 邮箱: {}",
                    userId, user.getName(), user.getEmail());
            // 3. 生成Token
            user.setRole(Constants.ROLE_USER);
            String token = JwtUtil.generateToken(user);
            log.info("用户token {}", token);
            // 4. 组装返回数据
            Map<String, Object> data = new HashMap<>();
            data.put("userId", userId);
            data.put("username", user.getName());
            data.put("token", token);

            return Result.success(data, "注册成功");
        } catch (IllegalArgumentException e) {
            return Result.paramError(e.getMessage());
        } catch (Exception e) {
            return Result.error(Constants.SERVER_ERROR_CODE, "注册失败：" + e.getMessage());
        }
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> params) {
        try {
            String userId = params.get("userId");
            String password = params.get("password");

            // 1. 参数校验
            if (userId == null || userId.isEmpty() || password == null || password.isEmpty()) {
                return Result.paramError("用户ID/密码不能为空");
            }

            // 2. 验证用户
            User user = userService.login(userId, password);
            log.info("User:{}",user);
            // 3. 生成Token
            String token = JwtUtil.generateToken(user);

            // 4. 组装返回数据
            Map<String, Object> data = new HashMap<>();
            data.put("userId", user.getUserId());
            data.put("username", user.getName());
            data.put("role", Constants.ROLE_USER);
            data.put("token", token);

            return Result.success(data, "登录成功");
        } catch (IllegalArgumentException e) {
            return Result.paramError(e.getMessage());
        } catch (Exception e) {
            return Result.error(Constants.SERVER_ERROR_CODE, "登录失败：" + e.getMessage());
        }
    }

    /**
     * 获取个人信息
     */
    @GetMapping("/profile")
    public Result<User> getProfile(@RequestHeader("Authorization") String authHeader) {
        try {
            // 1. 解析Token
            String token = authHeader.replace("Bearer ", "");
            String userId = JwtUtil.getUserIdFromToken(token);

            // 2. 查询用户信息
            User user = userService.getUserById(userId);
            if (user == null) {
                return Result.notFound("用户");
            }

            // 3. 脱敏
            user.setPassword(null);
            return Result.success(user);
        } catch (Exception e) {
            return Result.error(Constants.SERVER_ERROR_CODE, "获取个人信息失败：" + e.getMessage());
        }
    }

    /**
     * 更新个人信息
     */
    @PutMapping("/profile")
    public Result<Map<String, Object>> updateProfile(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody User user) {
        try {
            // 1. 解析Token获取用户ID
            String token = authHeader.replace("Bearer ", "");
            String userId = JwtUtil.getUserIdFromToken(token);

            // 2. 绑定用户ID（防止越权）
            user.setUserId(userId);

            // 3. 更新信息
            userService.updateUserProfile(user);

            Map<String, Object> data = new HashMap<>();
            data.put("userId", userId);
            data.put("updatedAt", System.currentTimeMillis());

            return Result.success(data, "更新个人信息成功");
        } catch (IllegalArgumentException e) {
            return Result.paramError(e.getMessage());
        } catch (Exception e) {
            return Result.error(Constants.SERVER_ERROR_CODE, "更新个人信息失败：" + e.getMessage());
        }
    }

    /**
     * 退出登录（前端清除Token即可，后端无需操作）
     */
    @PostMapping("/logout")
    public Result<Map<String, Boolean>> logout() {
        Map<String, Boolean> data = new HashMap<>();
        data.put("success", true);
        return Result.success(data, "退出登录成功");
    }
}