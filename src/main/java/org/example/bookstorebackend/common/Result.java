package org.example.bookstorebackend.common;

import lombok.Data;

/**
 * 通用响应结果封装类
 * 所有接口统一返回此格式，保证前端解析一致性
 */
@Data
public class Result<T> {
    /**
     * 响应码（参考Constants中的响应码常量）
     */
    private Integer code;

    /**
     * 响应提示信息
     */
    private String message;

    /**
     * 响应业务数据（泛型支持任意类型）
     */
    private T data;

    // 私有构造，禁止外部直接创建
    private Result() {}

    /**
     * 成功响应（无数据）
     */
    public static <T> Result<T> success() {
        return success(null, "成功");
    }

    /**
     * 成功响应（带数据）
     * @param data 业务数据
     */
    public static <T> Result<T> success(T data) {
        return success(data, "成功");
    }

    /**
     * 成功响应（带数据+自定义提示）
     * @param data 业务数据
     * @param message 提示信息
     */
    public static <T> Result<T> success(T data, String message) {
        Result<T> result = new Result<>();
        result.setCode(Constants.SUCCESS_CODE);
        result.setMessage(message);
        result.setData(data);
        return result;
    }

    /**
     * 错误响应（自定义码+提示）
     * @param code 错误码
     * @param message 错误提示
     */
    public static <T> Result<T> error(Integer code, String message) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMessage(message);
        result.setData(null);
        return result;
    }

    /**
     * 错误响应（使用预定义错误码）
     * @param code 预定义错误码（Constants中的响应码）
     */
    public static <T> Result<T> error(Integer code) {
        // 替换switch为if-else，解决“常量表达式”报错问题
        String message;
        if (code.equals(Constants.PARAM_ERROR_CODE)) {
            message = "参数错误";
        } else if (code.equals(Constants.UNAUTHORIZED_CODE)) {
            message = "请先登录";
        } else if (code.equals(Constants.FORBIDDEN_CODE)) {
            message = "权限不足";
        } else if (code.equals(Constants.NOT_FOUND_CODE)) {
            message = "资源不存在";
        } else if (code.equals(Constants.CONFLICT_CODE)) {
            message = "资源冲突";
        } else if (code.equals(Constants.SERVER_ERROR_CODE)) {
            message = "服务器内部错误";
        } else {
            message = "操作失败";
        }
        return error(code, message);
    }

    // ========== 常用错误响应快捷方法 ==========
    /**
     * 参数错误快捷响应
     * @param message 自定义参数错误提示
     */
    public static <T> Result<T> paramError(String message) {
        return error(Constants.PARAM_ERROR_CODE, message);
    }

    /**
     * 未登录快捷响应
     */
    public static <T> Result<T> unAuthorized() {
        return error(Constants.UNAUTHORIZED_CODE, "请先登录");
    }

    /**
     * 权限不足快捷响应
     */
    public static <T> Result<T> forbidden() {
        return error(Constants.FORBIDDEN_CODE, "权限不足，无法操作");
    }

    /**
     * 资源不存在快捷响应
     * @param resourceName 资源名称（如"图书"、"订单"）
     */
    public static <T> Result<T> notFound(String resourceName) {
        return error(Constants.NOT_FOUND_CODE, resourceName + "不存在");
    }

    /**
     * 资源冲突快捷响应
     * @param message 冲突提示（如"用户名已存在"）
     */
    public static <T> Result<T> conflict(String message) {
        return error(Constants.CONFLICT_CODE, message);
    }
}