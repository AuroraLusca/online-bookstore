package org.example.bookstorebackend.controller.admin;

import org.example.bookstorebackend.common.Constants;
import org.example.bookstorebackend.common.PageResult;
import org.example.bookstorebackend.common.Result;
import org.example.bookstorebackend.entity.Book;
import org.example.bookstorebackend.service.BookService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 管理端-图书控制器（/api/v1/admin/books）
 */
@RestController
@RequestMapping("/api/v1/admin/books")
public class AdminBookController {
    private final BookService bookService;

    public AdminBookController(BookService bookService) {
        this.bookService = bookService;
    }

    /**
     * 新增图书
     */
    @PostMapping
    public Result<String> addBook(@RequestBody Book book) {
        try {
            String bookId = bookService.addBook(book);
            return Result.success(bookId, "新增图书成功");
        } catch (IllegalArgumentException e) {
            return Result.paramError(e.getMessage());
        } catch (Exception e) {
            return Result.error(Constants.SERVER_ERROR_CODE, "新增图书失败：" + e.getMessage());
        }
    }

    /**
     * 编辑图书信息
     */
    @PutMapping("/{bookId}")
    public Result<Void> updateBook(@PathVariable String bookId, @RequestBody Book book) {
        try {
            // 绑定图书ID（防止前端传错）
            book.setBookId(bookId);
            bookService.updateBook(book);
            return Result.success(null, "更新图书成功");
        } catch (IllegalArgumentException e) {
            return Result.paramError(e.getMessage());
        } catch (Exception e) {
            return Result.error(Constants.SERVER_ERROR_CODE, "更新图书失败：" + e.getMessage());
        }
    }

    /**
     * 删除图书
     */
    @DeleteMapping("/{bookId}")
    public Result<Void> deleteBook(@PathVariable String bookId) {
        try {
            bookService.deleteBook(bookId);
            return Result.success(null, "删除图书成功");
        } catch (IllegalArgumentException e) {
            return Result.paramError(e.getMessage());
        } catch (Exception e) {
            return Result.error(Constants.SERVER_ERROR_CODE, "删除图书失败：" + e.getMessage());
        }
    }

    /**
     * 批量更新库存
     */
    @PostMapping("/batch/stock")
    public Result<Integer> batchUpdateStock(@RequestBody Map<String, List<Map<String, Object>>> params) {
        try {
            List<Map<String, Object>> items = params.get("items");
            int updatedCount = bookService.batchUpdateStock(items);
            return Result.success(updatedCount, "批量更新库存成功，共更新" + updatedCount + "本图书");
        } catch (IllegalArgumentException e) {
            return Result.paramError(e.getMessage());
        } catch (Exception e) {
            return Result.error(Constants.SERVER_ERROR_CODE, "批量更新库存失败：" + e.getMessage());
        }
    }

    /**
     * 查看所有图书（分页）
     */
    @GetMapping
    public Result<PageResult<Book>> getAdminBooks(
            @RequestParam(required = false) Integer pageNum,
            @RequestParam(required = false) Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Boolean isActive) {
        try {
            // 设置默认分页参数
            pageNum = pageNum == null ? Constants.DEFAULT_PAGE_NUM : pageNum;
            pageSize = pageSize == null ? Constants.DEFAULT_PAGE_SIZE : pageSize;

            PageResult<Book> pageResult = bookService.getAdminBooks(pageNum, pageSize, keyword, category, isActive);
            return Result.success(pageResult);
        } catch (Exception e) {
            return Result.error(Constants.SERVER_ERROR_CODE, "查询图书失败：" + e.getMessage());
        }
    }

    /**
     * 查看单本图书详情
     */
    @GetMapping("/{bookId}")
    public Result<Book> getAdminBookById(@PathVariable String bookId) {
        try {
            Book book = bookService.getAdminBookById(bookId);
            if (book == null) {
                return Result.notFound("图书");
            }
            return Result.success(book);
        } catch (Exception e) {
            return Result.error(Constants.SERVER_ERROR_CODE, "查询图书详情失败：" + e.getMessage());
        }
    }
}