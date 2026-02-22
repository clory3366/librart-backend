package com.library.utils;

import lombok.Data;
import java.io.Serializable;

/**
 * 统一响应结果类
 */
@Data
public class ResponseResult<T> implements Serializable {

    private Integer code;
    private String message;
    private T data;

    /**
     * 成功返回（带数据）
     */
    public static <T> ResponseResult<T> success(T data) {
        ResponseResult<T> result = new ResponseResult<>();
        result.setCode(200);
        result.setMessage("操作成功");
        result.setData(data);
        return result;
    }

    /**
     * 成功返回（自定义消息 + 数据）
     */
    public static <T> ResponseResult<T> success(String message, T data) {
        ResponseResult<T> result = new ResponseResult<>();
        result.setCode(200);
        result.setMessage(message);
        result.setData(data);
        return result;
    }

    /**
     * 成功返回（仅消息，无数据）- 新增
     */
    public static ResponseResult<Void> success(String message) {
        ResponseResult<Void> result = new ResponseResult<>();
        result.setCode(200);
        result.setMessage(message);
        result.setData(null);
        return result;
    }
    /**
     * 失败返回（默认500错误）
     */
    public static <T> ResponseResult<T> error(String message) {
        ResponseResult<T> result = new ResponseResult<>();
        result.setCode(500);
        result.setMessage(message);
        return result;
    }

    /**
     * 失败返回（自定义错误码）
     */
    public static <T> ResponseResult<T> error(Integer code, String message) {
        ResponseResult<T> result = new ResponseResult<>();
        result.setCode(code);
        result.setMessage(message);
        return result;
    }
}
