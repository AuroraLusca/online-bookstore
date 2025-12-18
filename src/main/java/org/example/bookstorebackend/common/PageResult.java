package org.example.bookstorebackend.common;

import lombok.Data;
import java.util.List;

/**
 * 通用分页结果封装类
 * 适配所有分页接口的返回格式，泛型支持任意数据类型
 */
@Data
public class PageResult<T> {
    /**
     * 总记录数
     */
    private Long total;

    /**
     * 当前页数据列表
     */
    private List<T> list;

    /**
     * 当前页码
     */
    private Integer pageNum;

    /**
     * 每页条数
     */
    private Integer pageSize;

    /**
     * 总页数（自动计算）
     */
    private Integer totalPage;

    // 无参构造
    public PageResult() {}

    /**
     * 有参构造（自动计算总页数）
     * @param list 当前页数据
     * @param total 总记录数
     * @param pageNum 当前页码
     * @param pageSize 每页条数
     */
    public PageResult(List<T> list, Long total, Integer pageNum, Integer pageSize) {
        this.list = list;
        this.total = total;
        this.pageNum = pageNum;
        this.pageSize = pageSize;
        // 计算总页数：向上取整（如总记录101，每页10条，总页数11）
        this.totalPage = (int) Math.ceil((double) total / pageSize);
    }

    /**
     * 快速创建空分页结果（无数据时使用）
     */
    public static <T> PageResult<T> empty(Integer pageNum, Integer pageSize) {
        return new PageResult<>(null, 0L, pageNum, pageSize);
    }
}