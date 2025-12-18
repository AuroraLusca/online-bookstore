package org.example.bookstorebackend.dao;

import org.example.bookstorebackend.common.PageResult;
import org.example.bookstorebackend.entity.User;

public interface UserDao {
    /**
     * 根据用户ID查询
     */
    User findUserByUserId(String userId);

    /**
     * 新增用户
     */
    void addUser(User user);

    /**
     * 更新用户个人信息
     */
    void updateUserProfile(User user);

    /**
     * 分页查询用户列表（管理端）
     */
    PageResult<User> findUserList(Integer pageNum, Integer pageSize, String keyword, String status);

    /**
     * 更新用户状态
     */
    void updateUserStatus(String userId, String status);
}