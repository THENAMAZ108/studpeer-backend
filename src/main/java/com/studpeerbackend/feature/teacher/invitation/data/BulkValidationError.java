package com.studpeerbackend.feature.teacher.invitation.data;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class BulkValidationError {
    private int row;
    private String field;
    private String message;
}
