package org.example.bookstorebackend.dao.impl;

import lombok.extern.slf4j.Slf4j;
import org.example.bookstorebackend.common.PageResult;
import org.example.bookstorebackend.dao.BaseDao;
import org.example.bookstorebackend.dao.BookDao;
import org.example.bookstorebackend.entity.Book;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Repository
@Slf4j
public class BookDaoImpl extends BaseDao implements BookDao {

    @Override
    public PageResult<Book> findClientBooks(Integer pageNum, Integer pageSize, String keyword) {
        // 1. 构建SQL
        StringBuilder countSql = new StringBuilder("SELECT COUNT(*) FROM books WHERE is_active = 1");
        StringBuilder listSql = new StringBuilder("SELECT * FROM books WHERE is_active = 1");
        // 关键字（书名/作者）
        if (keyword != null && !keyword.isEmpty()) {
            countSql.append(" AND book_title LIKE ? ");
            listSql.append(" AND book_title LIKE ? ");// OR category LIKE ?)
        }
        // 分类
//        if (category != null && !category.isEmpty()) {
//            countSql.append(" AND category = ?");
//            listSql.append(" AND category = ?");
//        }
        listSql.append(" LIMIT ?, ?");

        // 2. 绑定参数
        Object[] countParams = new Object[]{};
        Object[] listParams = new Object[]{};
//        if (keyword != null && !keyword.isEmpty() && category != null && !category.isEmpty()) {
//            String likeKeyword = "%" + keyword + "%";
//            countParams = new Object[]{likeKeyword, likeKeyword, category};
//            listParams = new Object[]{likeKeyword, likeKeyword, category, (pageNum - 1) * pageSize, pageSize};
//        } else
        if (keyword != null && !keyword.isEmpty()) {
            String likeKeyword = "%" + keyword + "%";
            countParams = new Object[]{likeKeyword, likeKeyword};
            listParams = new Object[]{likeKeyword, likeKeyword, (pageNum - 1) * pageSize, pageSize};
        }
//        else if (category != null && !category.isEmpty()) {
//            countParams = new Object[]{category};
//            listParams = new Object[]{category, (pageNum - 1) * pageSize, pageSize};
//        }
        else {
            listParams = new Object[]{(pageNum - 1) * pageSize, pageSize};
        }
        log.info("SQL语句：{},{}",countSql.toString(),listSql.toString());
        log.info("参数{},{}",countParams,listParams);
        // 3. 查询总数和列表
        Long total = jdbcTemplate.queryForObject(countSql.toString(), Long.class, countParams);
        List<Book> list = jdbcTemplate.query(listSql.toString(), getRowMapper(Book.class), listParams);

        return new PageResult<>(list, total, pageNum, pageSize);
    }

    @Override
    public Book findClientBookById(String bookId) {
        String sql = "SELECT * FROM books WHERE book_id = ? AND is_active = 1";
        try {
            return jdbcTemplate.queryForObject(sql, getRowMapper(Book.class), bookId);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public List<Map<String, Object>> findBookCategories() {
        String sql = """
                SELECT category AS categoryName, COUNT(*) AS count 
                FROM books 
                WHERE is_active = 1 
                GROUP BY category 
                ORDER BY count DESC
                """;
        return jdbcTemplate.queryForList(sql);
    }

    @Override
    public PageResult<Book> findAdminBooks(Integer pageNum, Integer pageSize, String keyword, String category, Boolean isActive) {
        // 1. 构建SQL
        StringBuilder countSql = new StringBuilder("SELECT COUNT(*) FROM books WHERE 1=1");
        StringBuilder listSql = new StringBuilder("SELECT * FROM books WHERE 1=1");
        // 关键字
        if (keyword != null && !keyword.isEmpty()) {
            countSql.append(" AND (book_title LIKE ? OR category LIKE ?)");
            listSql.append(" AND (book_title LIKE ? OR category LIKE ?)");
        }
        // 分类
        if (category != null && !category.isEmpty()) {
            countSql.append(" AND category = ?");
            listSql.append(" AND category = ?");
        }
        // 上架状态
        if (isActive != null) {
            countSql.append(" AND is_active = ?");
            listSql.append(" AND is_active = ?");
        }
        listSql.append(" LIMIT ?, ?");

        // 2. 绑定参数（简化版，实际可封装工具类）
        int paramCount = 0;
        Object[] countParams = new Object[]{};
        Object[] listParams = new Object[]{};
        String likeKeyword = keyword != null ? "%" + keyword + "%" : null;

        if (likeKeyword != null) paramCount += 2;
        if (category != null) paramCount += 1;
        if (isActive != null) paramCount += 1;

        // 组装count参数
        countParams = new Object[paramCount];
        int idx = 0;
        if (likeKeyword != null) {
            countParams[idx++] = likeKeyword;
            countParams[idx++] = likeKeyword;
        }
        if (category != null) countParams[idx++] = category;
        if (isActive != null) countParams[idx++] = isActive;

        // 组装list参数（count参数 + 分页）
        listParams = new Object[paramCount + 2];
        System.arraycopy(countParams, 0, listParams, 0, paramCount);
        listParams[paramCount] = (pageNum - 1) * pageSize;
        listParams[paramCount + 1] = pageSize;

        // 3. 查询
        Long total = jdbcTemplate.queryForObject(countSql.toString(), Long.class, countParams);
        List<Book> list = jdbcTemplate.query(listSql.toString(), getRowMapper(Book.class), listParams);

        return new PageResult<>(list, total, pageNum, pageSize);
    }

    @Override
    public Book findBookById(String bookId) {
        String sql = "SELECT * FROM books WHERE book_id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, getRowMapper(Book.class), bookId);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public void addBook(Book book) {
        String sql = """
                INSERT INTO books (book_id, series_id, book_title, publisher_id, price, 
                stock_quantity, min_stock_level, location, catalog, cover_image, is_active)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        jdbcTemplate.update(sql,
                book.getBookId(),
                book.getSeriesId(),
                book.getBookTitle(),
                book.getPublisherId(),
                book.getPrice(),
                book.getStockQuantity(),
                book.getMinStockLevel(),
                book.getLocation(),
                book.getCatalog(),
                book.getCoverImage(),
                book.getIsActive()
        );
    }

    @Override
    public void updateBook(Book book) {
        // 动态SQL：仅更新非空字段（简化版，实际可封装动态更新工具）
        StringBuilder sql = new StringBuilder("UPDATE books SET ");
        List<Object> params = new ArrayList<>();

        // 2.1 逐个判断字段是否非空，拼接SET子句 + 收集参数（顺序严格对应）
        if (book.getBookTitle() != null) {
            sql.append("book_title = ?, ");
            params.add(book.getBookTitle()); // 参数1：book_title
        }
        if (book.getPublisherId() != null) {
            sql.append("publisher_id = ?, ");
            params.add(book.getPublisherId()); // 参数2：publisher_id
        }
        if (book.getPrice() != null) {
            sql.append("price = ?, ");
            params.add(book.getPrice()); // 参数3：price
        }
        if (book.getStockQuantity() != null) {
            sql.append("stock_quantity = ?, ");
            params.add(book.getStockQuantity()); // 参数4：stock_quantity
        }
        if (book.getMinStockLevel() != null) {
            sql.append("min_stock_level = ?, ");
            params.add(book.getMinStockLevel()); // 参数5：min_stock_level
        }
        if (book.getLocation() != null) {
            sql.append("location = ?, ");
            params.add(book.getLocation()); // 参数6：location
        }
        if (book.getCatalog() != null) {
            sql.append("catalog = ?, ");
            params.add(book.getCatalog()); // 参数7：catalog
        }
        if (book.getCoverImage() != null) {
            sql.append("cover_image = ?, ");
            params.add(book.getCoverImage()); // 参数8：cover_image
        }
        if (book.getIsActive() != null) {
            sql.append("is_active = ?, ");
            params.add(book.getIsActive()); // 参数9：is_active
        }

        // 3. 校验：是否有需要更新的字段（避免生成 "UPDATE books SET  WHERE ..." 无效SQL）
        if (params.isEmpty()) {
            throw new IllegalArgumentException("未传入任何需要更新的图书字段");
        }

        // 4. 移除最后一个多余的逗号（核心：解决SET子句末尾逗号问题）
        sql.deleteCharAt(sql.length() - 2); // 删掉最后一个 ", " 的逗号（索引length-2是逗号的位置）

        // 5. 添加WHERE条件（绑定book_id）
        sql.append(" WHERE book_id = ?");
        params.add(book.getBookId()); // 最后一个参数：book_id（位置=params.size()）


        // 绑定参数（简化版，实际需按字段非空顺序绑定）
        jdbcTemplate.update(sql.toString(),params.toArray());
    }

    @Override
    public void deleteBook(String bookId) {
        String sql = "DELETE FROM books WHERE book_id = ?";
        jdbcTemplate.update(sql, bookId);
    }

    @Override
    public void updateBookStock(String bookId, Integer stockQuantity) {
        String sql = "UPDATE books SET stock_quantity = ? WHERE book_id = ?";
        jdbcTemplate.update(sql, stockQuantity, bookId);
    }

    @Override
    public void decreaseStock(String bookId, Integer quantity) {
        String sql = "UPDATE books SET stock_quantity = stock_quantity - ? WHERE book_id = ?";
        jdbcTemplate.update(sql, quantity, bookId);
    }

    @Override
    public void increaseStock(String bookId, Integer quantity) {
        String sql = "UPDATE books SET stock_quantity = stock_quantity + ? WHERE book_id = ?";
        jdbcTemplate.update(sql, quantity, bookId);
    }

    @Override
    public List<Book> findSeriesBooks(String seriesId) {
        String sql = "SELECT * FROM books WHERE series_id = ?";
        try {
            return jdbcTemplate.query(sql, getRowMapper(Book.class), seriesId);
        } catch (Exception e) {
            return null;
        }
    }
}