package com.studpeerbackend.feature.teacher.submission.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SubmissionOverviewResponse {
    private UUID studentId;
    private String studentFullName;
    private LocalDateTime submittedAt;
    private String link;
    private String fileName;
    private String contentType;
}