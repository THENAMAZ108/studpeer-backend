package com.studpeerbackend.rest;

import com.studpeerbackend.exception.BulkValidationException;
import com.studpeerbackend.exception.BusinessException;
import com.studpeerbackend.exception.ErrorCode;
import com.studpeerbackend.feature.teacher.invitation.data.BulkErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiError> handleBusiness(BusinessException ex, HttpServletRequest req) {
        ErrorCode ec = ex.getErrorCode();
        log.warn(
                "BusinessException: code={}, message={}, path={}",
                ec.getCode(), ec.getMessage(), req.getRequestURI());

        ApiError body = new ApiError(
                Instant.now(),
                ec.getStatus().value(),
                ec.getCode(),
                ex.getMessage(),
                req.getRequestURI()
        );
        return ResponseEntity.status(ec.getStatus()).body(body);
    }

    @ExceptionHandler(BulkValidationException.class)
    public ResponseEntity<BulkErrorResponse> handleBulkValidation(
            BulkValidationException ex,
            HttpServletRequest req
    ) {
        log.warn(
                "BulkValidation failed: message={}, path={}",
                ex.getMessage(), req.getRequestURI()
        );

        BulkErrorResponse body = new BulkErrorResponse(
                "BULK_VALIDATION_FAILED",
                ex.getErrors()
        );
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(body);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGeneric(Exception ex, HttpServletRequest req) {
        log.error(
                "At path={} Unhandled {}: {}",
                req.getRequestURI(), ex.getClass().getSimpleName(), ex.getMessage(), ex);

        ErrorCode ec = ErrorCode.INTERNAL_SERVER_ERROR;

        ApiError body = new ApiError(
                Instant.now(),
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                ec.getCode(),
                ec.getMessage(),
                req.getRequestURI()
        );
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(body);
    }
}
