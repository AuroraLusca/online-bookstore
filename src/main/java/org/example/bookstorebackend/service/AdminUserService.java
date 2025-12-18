package org.example.bookstorebackend.service;

import org.example.bookstorebackend.common.Constants;
import org.example.bookstorebackend.dao.UserDao;
import org.example.bookstorebackend.entity.User;
import org.springframework.stereotype.Service;

/**
 * 管理端-用户服务（管理员账号相关）
 */
@Service
public class AdminUserService {
    private final UserDao userDao;

    public AdminUserService(UserDao userDao) {
        this.userDao = userDao;
    }

    /**
     * 根据用户名查询管理员（仅角色为ADMIN的用户）
     */
    public User getAdminByUsername(String username) {
        User admin = userDao.findUserByUserId(username);
        if (admin == null || !Constants.ROLE_ADMIN.equals(admin.getRole())) {
            return null;
        }
        return admin;
    }

    /**
     * 根据管理员ID查询信息
     */
    public User getAdminByUserId(String adminId) {
        return userDao.findUserByUserId(adminId);
    }
}