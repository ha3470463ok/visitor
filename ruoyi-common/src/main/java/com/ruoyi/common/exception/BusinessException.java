package com.ruoyi.common.exception;

public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;
    private Integer code;
    private String message;
    private String detailMessage;


    public BusinessException() {
    }

    public BusinessException(String message) {
        this.message = message;
    }

    public BusinessException(String message, Integer code) {
        this.message = message;
        this.code = code;
    }

    public String getDetailMessage() {
        return this.detailMessage;
    }

    public BusinessException setDetailMessage(String detailMessage) {
        this.detailMessage = detailMessage;
        return this;
    }

    public String getMessage() {
        return this.message;
    }

    public BusinessException setMessage(String message) {
        this.message = message;
        return this;
    }

    public Integer getCode() {
        return this.code;
    }
}
