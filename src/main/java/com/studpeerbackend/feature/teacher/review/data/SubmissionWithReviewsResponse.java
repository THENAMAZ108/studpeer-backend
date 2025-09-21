package com.studpeerbackend.feature.teacher.review.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubmissionWithReviewsResponse {
    private UUID submissionStudentId;
    private String studentFullName;
    private LocalDateTime submittedAt;
    private String link;
    private String fileName;
    private String contentType;
    private List<ReviewForSubmissionResponse> reviews;
}
