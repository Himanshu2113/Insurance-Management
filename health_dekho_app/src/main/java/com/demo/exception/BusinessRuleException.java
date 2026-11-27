package com.demo.exception;

import org.springframework.http.HttpStatus;

/** A deterministic business-rule violation (eligibility, duplicate registration, etc.). */
public class BusinessRuleException extends RuntimeException {

    private final HttpStatus status;

    public BusinessRuleException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public static BusinessRuleException unprocessable(String message) {
        return new BusinessRuleException(HttpStatus.UNPROCESSABLE_ENTITY, message);
    }

    public static BusinessRuleException conflict(String message) {
        return new BusinessRuleException(HttpStatus.CONFLICT, message);
    }

    public HttpStatus getStatus() {
        return status;
    }
}
