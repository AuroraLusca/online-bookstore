package org.example.bookstorebackend.service;

import lombok.extern.slf4j.Slf4j;
import org.example.bookstorebackend.common.Constants;
import org.example.bookstorebackend.common.PageResult;
import org.example.bookstorebackend.dao.UserDao;
import org.example.bookstorebackend.entity.User;
import org.example.bookstorebackend.util.PasswordUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 客户端+管理端通用用户服务（确保所有被Controller调用的方法都为public，且签名匹配）
 */
@Service
@Slf4j
public class UserService {
    private final UserDao userDao;

    // 构造器注入（必须public，Spring才能注入）
    public UserService(UserDao userDao) {
        this.userDao = userDao;
    }

    // ===================== 客户端接口（AuthController调用） =====================
    /**
     * 用户注册（AuthController.register调用）
     */
    @Transactional(rollbackFor = Exception.class)
    public String register(User user) {
        // 1. 校验用户名唯一性--待检验
        if (userDao.findUserByUserId(user.getUserId()) != null) {
            throw new IllegalArgumentException("用户名已存在");
        }

        // 2. 加密密码--待检验
        user.setPassword(PasswordUtil.encryptPassword(user.getPassword()));
        log.info("密码{}",user.getPassword());
        // 3. 补充默认值
        if (user.getRole() == null) {
            user.setRole(Constants.ROLE_USER);
        }
        if (user.getStatus() == null) {
            user.setStatus(Constants.USER_STATUS_ENABLED);
        }
        if (user.getCreditRating() == null) {
            user.setCreditRating(1);
        }

        // 4. 保存用户
        userDao.addUser(user);
        return user.getUserId();
    }

    /**
     * 用户登录（AuthController.login调用）
     */
    public User login(String userId, String password) {
        // 1. 查询用户
        User user = userDao.findUserByUserId(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户ID不存在");
        }

        // 2. 校验状态
        if (Constants.USER_STATUS_DISABLED.equals(user.getStatus())) {
            throw new IllegalArgumentException("账号已被禁用");
        }

        // 3. 校验密码
        if (!PasswordUtil.matchPassword(password, user.getPassword())) {
            throw new IllegalArgumentException("密码错误");
        }

        return user;
    }

    /**
     * 根据用户ID查询信息（AuthController.getProfile/updateProfile、OrderService调用）
     * 【修复点】确保方法名、参数、返回值与Controller调用一致
     */
    public User getUserById(String userId) {
        if (!StringUtils.hasText(userId)) {
            throw new IllegalArgumentException("用户ID不能为空");
        }
        return userDao.findUserByUserId(userId);
    }

    /**
     * 更新用户个人信息（AuthController.updateProfile调用）
     * 【修复点】确保方法名、参数与Controller调用一致
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateUserProfile(User user) {
        if (!StringUtils.hasText(user.getUserId())) {
            throw new IllegalArgumentException("用户ID不能为空");
        }
        if (userDao.findUserByUserId(user.getUserId()) == null) {
            throw new IllegalArgumentException("用户不存在");
        }

        // 仅更新允许修改的字段：name/email/phone/address
        userDao.updateUserProfile(user);
    }

    // ===================== 管理端接口（AdminUserController调用） =====================
    /**
     * 管理端-分页查询所有用户（AdminUserController.getUserList调用）
     * 【修复点】确保方法名、参数、返回值与Controller调用完全一致
     */
    public PageResult<User> getUserList(Integer pageNum, Integer pageSize, String keyword, String status) {
        pageNum = pageNum == null || pageNum < 1 ? Constants.DEFAULT_PAGE_NUM : pageNum;
        pageSize = pageSize == null || pageSize < 1 ? Constants.DEFAULT_PAGE_SIZE : pageSize;
        keyword = StringUtils.hasText(keyword) ? keyword.trim() : null;
        status = StringUtils.hasText(status) ? status : null;

        return userDao.findUserList(pageNum, pageSize, keyword, status);
    }

    /**
     * 管理端-更新用户状态（禁用/启用）（AdminUserController.updateUserStatus调用）
     * 【修复点】确保方法名、参数与Controller调用一致
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateUserStatus(String userId, String status) {
        if (!StringUtils.hasText(userId)) {
            throw new IllegalArgumentException("用户ID不能为空");
        }
        if (!Constants.USER_STATUS_ENABLED.equals(status) && !Constants.USER_STATUS_DISABLED.equals(status)) {
            throw new IllegalArgumentException("状态只能是ENABLED或DISABLED");
        }
        if (userDao.findUserByUserId(userId) == null) {
            throw new IllegalArgumentException("用户不存在");
        }

        userDao.updateUserStatus(userId, status);
    }
}