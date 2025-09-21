package com.studpeerbackend.exception;

import com.studpeerbackend.feature.teacher.invitation.data.BulkValidationError;
import lombok.Getter;

import java.util.List;

@Getter
public class BulkValidationException extends RuntimeException {
    private final List<BulkValidationError> errors;

    public BulkValidationException(String msg, List<BulkValidationError> errors) {
        super(msg);
        this.errors = errors;
    }
}
