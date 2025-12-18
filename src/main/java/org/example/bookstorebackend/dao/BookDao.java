package org.example.bookstorebackend.dao;

import org.example.bookstorebackend.common.PageResult;
import org.example.bookstorebackend.entity.Book;

import java.util.List;
import java.util.Map;

public interface BookDao {
    /**
     * 客户端分页查询图书（仅上架）
     */
    PageResult<Book> findClientBooks(Integer pageNum, Integer pageSize, String keyword);

    /**
     * 客户端查询图书详情（仅上架）
     */
    Book findClientBookById(String bookId);

    /**
     * 查询图书分类及数量
     */
    List<Map<String, Object>> findBookCategories();

    /**
     * 管理端分页查询所有图书
     */
    PageResult<Book> findAdminBooks(Integer pageNum, Integer pageSize, String keyword, String category, Boolean isActive);

    /**
     * 管理端查询图书详情（所有状态）
     */
    Book findBookById(String bookId);

    /**
     * 新增图书
     */
    void addBook(Book book);

    /**
     * 更新图书信息
     */
    void updateBook(Book book);

    /**
     * 删除图书
     */
    void deleteBook(String bookId);

    /**
     * 更新图书库存
     */
    void updateBookStock(String bookId, Integer stockQuantity);

    /**
     * 扣减库存
     */
    void decreaseStock(String bookId, Integer quantity);

    /**
     * 增加库存
     */
    void increaseStock(String bookId, Integer quantity);

    /**
     * 查找丛书
     * @param seriesId
     * @return
     */
    List<Book> findSeriesBooks(String seriesId);
}