package com.studpeerbackend.rest;

import com.studpeerbackend.exception.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiError> handleBusiness(BusinessException ex, HttpServletRequest req) {
        var ec   = ex.getErrorCode();
        var body = new ApiError(
                Instant.now(),
                ec.getStatus().value(),
                ec.getCode(),       // здесь name() из enum
                ec.getMessage(),
                req.getRequestURI()
        );
        return ResponseEntity.status(ec.getStatus()).body(body);
    }

    // … остальной код без изменений
}

