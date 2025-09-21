package com.studpeerbackend.feature.teacher.invitation.data;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class BulkErrorResponse {
    private String error;
    private List<BulkValidationError> details;
}
