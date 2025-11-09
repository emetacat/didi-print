package com.didiprint.common;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public R handle(Exception e) {
        e.printStackTrace();
        return R.error(e.getMessage());
    }
}
