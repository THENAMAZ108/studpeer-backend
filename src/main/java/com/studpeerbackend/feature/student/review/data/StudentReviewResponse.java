package com.studpeerbackend.feature.student.review.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentReviewResponse {
    private Integer grade;
    private String comment;
    private LocalDateTime reviewedAt;
}
