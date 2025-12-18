//package org.example.bookstorebackend.config;
//
//import com.alibaba.druid.pool.DruidDataSource;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.jdbc.core.JdbcTemplate;
//import org.springframework.jdbc.datasource.DataSourceTransactionManager;
//import org.springframework.transaction.PlatformTransactionManager;
//import org.springframework.transaction.annotation.EnableTransactionManagement;
//
//import javax.sql.DataSource;
//import java.sql.SQLException;
//
///**
// * 数据库配置类：
// * 1. 配置Druid连接池（高性能、监控能力强）
// * 2. 配置JdbcTemplate（简化JDBC操作）
// * 3. 配置事务管理器（支持@Transactional注解）
// */
//@Configuration
//@EnableTransactionManagement // 开启事务管理（配合@Transactional）
//public class JdbcConfig {
//
//    // 从application.properties读取数据库配置
//    @Value("${spring.datasource.url}")
//    private String dbUrl;
//
//    @Value("${spring.datasource.username}")
//    private String username;
//
//    @Value("${spring.datasource.password}")
//    private String password;
//
//    @Value("${spring.datasource.driver-class-name}")
//    private String driverClassName;
//
//    @Value("${spring.datasource.druid.initial-size:5}")
//    private int initialSize;
//
//    @Value("${spring.datasource.druid.min-idle:5}")
//    private int minIdle;
//
//    @Value("${spring.datasource.druid.max-active:20}")
//    private int maxActive;
//
//    @Value("${spring.datasource.druid.max-wait:60000}")
//    private int maxWait;
//
//    /**
//     * 配置Druid数据源（替代Spring默认的HikariCP）
//     */
//    @Bean
//    public DataSource dataSource() {
//        DruidDataSource datasource = new DruidDataSource();
//        // 基础连接配置
//        datasource.setUrl(dbUrl);
//        datasource.setUsername(username);
//        datasource.setPassword(password);
//        datasource.setDriverClassName(driverClassName);
//
//        // 连接池配置
//        datasource.setInitialSize(initialSize);
//        datasource.setMinIdle(minIdle);
//        datasource.setMaxActive(maxActive);
//        datasource.setMaxWait(maxWait);
//
//        // 可选：开启监控统计（生产环境建议开启）
//        try {
//            datasource.setFilters("stat,wall"); // stat=监控统计，wall=防SQL注入
//        } catch (SQLException e) {
//            throw new RuntimeException("Druid数据源过滤器配置失败", e);
//        }
//        return datasource;
//    }
//
//    /**
//     * 配置JdbcTemplate（DAO层核心依赖）
//     */
//    @Bean
//    public JdbcTemplate jdbcTemplate(DataSource dataSource) {
//        return new JdbcTemplate(dataSource);
//    }
//
//    /**
//     * 配置事务管理器（支持@Transactional注解）
//     */
//    @Bean
//    public PlatformTransactionManager transactionManager(DataSource dataSource) {
//        return new DataSourceTransactionManager(dataSource);
//    }
//}