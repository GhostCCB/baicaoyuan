package com.baicaoyuan.common;

public enum ErrorCode {
    SUCCESS("200", "success"),
    BAD_REQUEST("400", "请求参数不合法"),
    UNAUTHORIZED("401", "用户未登录"),
    FORBIDDEN("403", "无权执行该操作"),
    RESOURCE_NOT_FOUND("404", "资源不存在"),
    INTERNAL_ERROR("500", "服务器异常");

    private final String code;
    private final String defaultMessage;

    ErrorCode(String code, String defaultMessage) {
        this.code = code;
        this.defaultMessage = defaultMessage;
    }

    public String getCode() {
        return code;
    }

    public String getDefaultMessage() {
        return defaultMessage;
    }
}
