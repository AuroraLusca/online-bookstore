package org.example.bookstorebackend.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

/**
 * 图书实体（对应数据库 books 表）
 */
@Data
public class Book {
    /**
     * 书号（ISBN，主键）
     */
    private String bookId;

    /**
     * 丛书ID（自关联 books.book_id，非丛书为NULL）
     */
    private String seriesId;

    /**
     * 书名
     */
    private String bookTitle;

    /**
     * 出版社ID（外键关联 publishers.publisher_id）
     */
    private Integer publisherId;

    /**
     * 售价
     */
    private BigDecimal price;

    /**
     * 库存量
     */
    private Integer stockQuantity;

    /**
     * 最低库存量
     */
    private Integer minStockLevel;

    /**
     * 库存存放位置
     */
    private String location;

    /**
     * 图书目录
     */
    private String catalog;

    /**
     * 封皮图片路径
     */
    private String coverImage;

    /**
     * 是否上架（1=上架，0=下架）
     */
    private Boolean isActive;

    /**
     * 图书分类（接口筛选用）
     */
    private String category;

    /**
     * 作者名称（冗余字段，方便前端展示，实际关联 book_authors 表）
     */
    private String author;

    /**
     * 图书描述（接口详情页展示）
     */
    private String description;
    /**
     * 丛书
     */
    private List<Book> bookList;
}