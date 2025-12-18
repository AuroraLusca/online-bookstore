package org.example.bookstorebackend.controller.client;

import org.example.bookstorebackend.common.Constants;
import org.example.bookstorebackend.common.PageResult;
import org.example.bookstorebackend.common.Result;
import org.example.bookstorebackend.entity.Book;
import org.example.bookstorebackend.service.BookService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 客户端-图书控制器（/api/v1/client/books）
 */
@RestController
@RequestMapping("/api/v1/client/books")
public class BookController {
    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    /**
     * 搜索/筛选图书（分页）
     */
    @GetMapping
    public Result<PageResult<Book>> getClientBooks(
            @RequestParam(required = false) Integer pageNum,
            @RequestParam(required = false) Integer pageSize,
            @RequestParam(required = false) String keyword
            //@RequestParam(required = false) String category
            //,@RequestParam(required = false) String sort
            ) {
        try {
            // 默认分页参数
            pageNum = pageNum == null ? Constants.DEFAULT_PAGE_NUM : pageNum;
            pageSize = pageSize == null ? Constants.DEFAULT_PAGE_SIZE : pageSize;

            PageResult<Book> pageResult = bookService.getClientBooks(pageNum, pageSize, keyword);
            return Result.success(pageResult);
        } catch (Exception e) {
            return Result.error(Constants.SERVER_ERROR_CODE, "查询图书失败：" + e.getMessage());
        }
    }

    /**
     * 查看图书详情
     */
    @GetMapping("/{bookId}")
    public Result<Book> getBookDetail(@PathVariable String bookId) {
        try {
            Book book = bookService.getClientBookDetail(bookId);
            if (book == null) {
                return Result.notFound("图书");
            }
            return Result.success(book);
        } catch (Exception e) {
            return Result.error(Constants.SERVER_ERROR_CODE, "查询图书详情失败：" + e.getMessage());
        }
    }

    /**
     * 查看图书分类
     */
    @GetMapping("/categories")
    public Result<List<Map<String, Object>>> getBookCategories() {
        try {
            List<Map<String, Object>> categories = bookService.getBookCategories();
            return Result.success(categories);
        } catch (Exception e) {
            return Result.error(Constants.SERVER_ERROR_CODE, "查询图书分类失败：" + e.getMessage());
        }
    }
}