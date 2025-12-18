package org.example.bookstorebackend.service;

import org.example.bookstorebackend.common.Constants;
import org.example.bookstorebackend.common.PageResult;
import org.example.bookstorebackend.dao.BookDao;
import org.example.bookstorebackend.entity.Book;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 图书核心服务（客户端+管理端通用）
 */
@Service
public class BookService {
    private final BookDao bookDao;

    public BookService(BookDao bookDao) {
        this.bookDao = bookDao;
    }

    // ===================== 客户端接口 =====================
    public PageResult<Book> getClientBooks(Integer pageNum, Integer pageSize,
                                           String keyword) {
        pageNum = pageNum == null || pageNum < 1 ? Constants.DEFAULT_PAGE_NUM : pageNum;
        pageSize = pageSize == null || pageSize < 1 || pageSize > Constants.MAX_PAGE_SIZE ? Constants.DEFAULT_PAGE_SIZE : pageSize;
        keyword = StringUtils.hasText(keyword) ? keyword.trim() : null;
        //category = StringUtils.hasText(category) ? category.trim() : null;
        return bookDao.findClientBooks(pageNum, pageSize, keyword);
    }

    public Book getClientBookDetail(String bookId) {
        if (!StringUtils.hasText(bookId)) {
            throw new IllegalArgumentException("图书ID不能为空");
        }
        Book book = bookDao.findClientBookById(bookId);
        if(book.getSeriesId() != null){
            List<Book> bookList = bookDao.findSeriesBooks(bookId);
            book.setBookList(bookList);
        }

        if (book == null) {
            throw new IllegalArgumentException("图书不存在或已下架");
        }
        return book;
    }

    /**
     * 查询图书分类及对应数量（客户端）
     */
    public List<Map<String, Object>> getBookCategories() {
        return bookDao.findBookCategories();
    }

    // ===================== 管理端接口 =====================
    public PageResult<Book> getAdminBooks(Integer pageNum, Integer pageSize,
                                          String keyword, String category, Boolean isActive) {
        pageNum = pageNum == null || pageNum < 1 ? Constants.DEFAULT_PAGE_NUM : pageNum;
        pageSize = pageSize == null || pageSize < 1 || pageSize > 100 ? 20 : pageSize;
        keyword = StringUtils.hasText(keyword) ? keyword.trim() : null;
        category = StringUtils.hasText(category) ? category.trim() : null;
        return bookDao.findAdminBooks(pageNum, pageSize, keyword, category, isActive);
    }

    public Book getAdminBookById(String bookId) {
        if (!StringUtils.hasText(bookId)) {
            throw new IllegalArgumentException("图书ID不能为空");
        }
        Book book = bookDao.findBookById(bookId);
        if (book == null) {
            throw new IllegalArgumentException("图书不存在");
        }
        return book;
    }

    public String addBook(Book book) {
        // 核心参数校验
        if (!StringUtils.hasText(book.getBookId())) {
            throw new IllegalArgumentException("图书ID（ISBN）不能为空");
        }
        if (!StringUtils.hasText(book.getBookTitle())) {
            throw new IllegalArgumentException("图书标题不能为空");
        }
        if (book.getPublisherId() == null || book.getPublisherId() < 1) {
            throw new IllegalArgumentException("出版社ID不能为空且必须大于0");
        }
        if (book.getPrice() == null || book.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("图书售价必须大于0");
        }
        if (book.getStockQuantity() == null || book.getStockQuantity() < 0) {
            throw new IllegalArgumentException("库存量不能为负数");
        }

        // 检查ISBN唯一性
        if (bookDao.findBookById(book.getBookId()) != null) {
            throw new IllegalArgumentException("图书ID（ISBN）已存在");
        }

        // 补充默认值
        if (book.getIsActive() == null) {
            book.setIsActive(true);
        }
        if (book.getMinStockLevel() == null) {
            book.setMinStockLevel(0);
        }

        bookDao.addBook(book);
        return book.getBookId();
    }

    public void updateBook(Book book) {
        if (!StringUtils.hasText(book.getBookId())) {
            throw new IllegalArgumentException("图书ID不能为空");
        }
        if (bookDao.findBookById(book.getBookId()) == null) {
            throw new IllegalArgumentException("图书不存在，无法更新");
        }
        if (book.getPrice() != null && book.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("图书售价必须大于0");
        }
        if (book.getStockQuantity() != null && book.getStockQuantity() < 0) {
            throw new IllegalArgumentException("库存量不能为负数");
        }

        bookDao.updateBook(book);
    }

    public void deleteBook(String bookId) {
        if (!StringUtils.hasText(bookId)) {
            throw new IllegalArgumentException("图书ID不能为空");
        }
        if (bookDao.findBookById(bookId) == null) {
            throw new IllegalArgumentException("图书不存在，无法删除");
        }
        bookDao.deleteBook(bookId);
    }

    @Transactional(rollbackFor = Exception.class)
    public int batchUpdateStock(List<Map<String, Object>> stockList) {
        if (stockList == null || stockList.isEmpty()) {
            throw new IllegalArgumentException("库存更新列表不能为空");
        }

        int successCount = 0;
        for (Map<String, Object> item : stockList) {
            String bookId = (String) item.get("bookId");
            Integer stock = (Integer) item.get("stockQuantity");

            if (!StringUtils.hasText(bookId) || stock == null || stock < 0) {
                throw new IllegalArgumentException("库存更新参数非法：" + item);
            }
            if (bookDao.findBookById(bookId) == null) {
                throw new IllegalArgumentException("图书ID不存在：" + bookId);
            }

            bookDao.updateBookStock(bookId, stock);
            successCount++;
        }
        return successCount;
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean decreaseStock(String bookId, Integer quantity) {
        if (!StringUtils.hasText(bookId)) {
            throw new IllegalArgumentException("图书ID不能为空");
        }
        if (quantity == null || quantity < 1) {
            throw new IllegalArgumentException("扣减数量必须大于0");
        }

        Book book = bookDao.findBookById(bookId);
        if (book == null || !book.getIsActive()) {
            throw new IllegalArgumentException("图书不存在或已下架");
        }
        if (book.getStockQuantity() < quantity) {
            return false;
        }

        bookDao.decreaseStock(bookId, quantity);
        return true;
    }

    @Transactional(rollbackFor = Exception.class)
    public void increaseStock(String bookId, Integer quantity) {
        if (!StringUtils.hasText(bookId)) {
            throw new IllegalArgumentException("图书ID不能为空");
        }
        if (quantity == null || quantity < 1) {
            throw new IllegalArgumentException("增加数量必须大于0");
        }
        if (bookDao.findBookById(bookId) == null) {
            throw new IllegalArgumentException("图书不存在");
        }

        bookDao.increaseStock(bookId, quantity);
    }
}