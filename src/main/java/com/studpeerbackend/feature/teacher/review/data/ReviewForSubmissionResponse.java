package com.studpeerbackend.feature.teacher.review.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReviewForSubmissionResponse {
    private UUID submissionStudentId;
    private UUID reviewerId;
    private String reviewerFullName;
    private Integer grade;
    private String comment;
    private LocalDateTime reviewedAt;
}

