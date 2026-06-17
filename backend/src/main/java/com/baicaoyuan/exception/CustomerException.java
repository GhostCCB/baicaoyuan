package com.baicaoyuan.exception;

import com.baicaoyuan.common.ErrorCode;

public class CustomerException extends RuntimeException {
    private String code;
    private String msg;

    public CustomerException(ErrorCode errorCode, String msg) {
        this.code = errorCode.getCode();
        this.msg = msg;
    }

    public CustomerException(String code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public CustomerException(String msg) {
        this.code = ErrorCode.BAD_REQUEST.getCode();
        this.msg = msg;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getMsg() { return msg; }
    public void setMsg(String msg) { this.msg = msg; }
}
