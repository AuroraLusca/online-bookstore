package org.example.bookstorebackend.dao;

import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;

/**
 * DAO 基础类，提供通用 RowMapper 和 JdbcTemplate 注入
 */
@Component
public class BaseDao {
    @Resource
    protected JdbcTemplate jdbcTemplate;

    /**
     * 通用实体映射器（自动匹配驼峰字段）
     */
    protected <T> RowMapper<T> getRowMapper(Class<T> clazz) {
        return new BeanPropertyRowMapper<>(clazz);
    }
}