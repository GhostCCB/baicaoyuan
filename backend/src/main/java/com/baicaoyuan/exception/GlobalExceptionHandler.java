package com.baicaoyuan.exception;

import com.baicaoyuan.common.ErrorCode;
import com.baicaoyuan.common.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestControllerAdvice(basePackages = "com.baicaoyuan.controller")
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(CustomerException.class)
    public ResponseEntity<Result<Void>> customerError(CustomerException e) {
        log.warn("业务校验失败: {}", e.getMsg());
        return ResponseEntity.badRequest().body(Result.error(e.getMsg(), e.getCode()));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Result<Void>> accessDenied(AccessDeniedException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Result.error(ErrorCode.FORBIDDEN, ErrorCode.FORBIDDEN.getDefaultMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Result<Map<String, String>>> validationError(MethodArgumentNotValidException e) {
        Map<String, String> fieldErrors = fieldErrors(e.getBindingResult().getFieldErrors());
        return ResponseEntity.badRequest()
                .body(Result.error(ErrorCode.BAD_REQUEST, ErrorCode.BAD_REQUEST.getDefaultMessage(), fieldErrors));
    }

    @ExceptionHandler(BindException.class)
    public ResponseEntity<Result<Map<String, String>>> bindError(BindException e) {
        Map<String, String> fieldErrors = fieldErrors(e.getBindingResult().getFieldErrors());
        return ResponseEntity.badRequest()
                .body(Result.error(ErrorCode.BAD_REQUEST, ErrorCode.BAD_REQUEST.getDefaultMessage(), fieldErrors));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<Void>> error(Exception e) {
        log.error("服务器异常", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Result.error(ErrorCode.INTERNAL_ERROR, ErrorCode.INTERNAL_ERROR.getDefaultMessage()));
    }

    private Map<String, String> fieldErrors(List<FieldError> errors) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        errors.forEach(error -> fieldErrors.putIfAbsent(error.getField(), error.getDefaultMessage()));
        return fieldErrors;
    }
}
