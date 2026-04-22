package com.example.diary.exception;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

/**
 * 统一错误返回结构。
 * 当前项目中发生异常时，ControllerAdvice 会返回这个对象给前端。
 */
public class ApiErrorResponse {

    // HTTP 状态码，例如 400 / 404 / 500
    private int status;
    // 人类可读的错误提示信息
    private String message;

    // 指定时间序列化格式，避免默认格式不统一
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime timestamp;

    public ApiErrorResponse(int status, String message) {
        this.status = status;
        this.message = message;
        this.timestamp = LocalDateTime.now();
    }

    public int getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}
