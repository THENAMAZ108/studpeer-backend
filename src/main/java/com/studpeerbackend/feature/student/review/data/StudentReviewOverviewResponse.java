package com.studpeerbackend.feature.student.review.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentReviewOverviewResponse {
    private UUID submissionId;
    private UUID submissionStudentId;
    private String submissionStudentFullName;
    private LocalDateTime submittedAt;
    private String link;
    private String fileName;
    private String contentType;
    private Integer grade;
    private String comment;
    private LocalDateTime reviewedAt;
}