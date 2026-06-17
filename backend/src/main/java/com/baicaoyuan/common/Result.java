package com.baicaoyuan.common;

public class Result<T> {
    private String code;
    private String msg;
    private T data;

    public static <T> Result<T> success() {
        Result<T> result = new Result<>();
        result.setCode(ErrorCode.SUCCESS.getCode());
        result.setMsg(ErrorCode.SUCCESS.getDefaultMessage());
        return result;
    }

    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(ErrorCode.SUCCESS.getCode());
        result.setMsg(ErrorCode.SUCCESS.getDefaultMessage());
        result.setData(data);
        return result;
    }

    public static <T> Result<T> error(String msg) {
        return error(ErrorCode.INTERNAL_ERROR, msg);
    }

    public static <T> Result<T> error(ErrorCode errorCode, String msg) {
        Result<T> result = new Result<>();
        result.setCode(errorCode.getCode());
        result.setMsg(msg);
        return result;
    }

    public static <T> Result<T> error(String msg, String code) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMsg(msg);
        return result;
    }

    public static <T> Result<T> error(ErrorCode errorCode, String msg, T data) {
        Result<T> result = error(errorCode, msg);
        result.setData(data);
        return result;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getMsg() { return msg; }
    public void setMsg(String msg) { this.msg = msg; }
    public T getData() { return data; }
    public void setData(T data) { this.data = data; }
}
