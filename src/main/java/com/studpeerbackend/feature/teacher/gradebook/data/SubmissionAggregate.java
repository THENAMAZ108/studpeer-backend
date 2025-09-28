package com.studpeerbackend.feature.teacher.gradebook.data;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class SubmissionAggregate {
    private UUID assignmentId;
    private UUID studentId;
    private LocalDateTime submittedAt;
    private String submissionStatus;
    private BigDecimal avgScore;
    private int reviewsCount;
}
