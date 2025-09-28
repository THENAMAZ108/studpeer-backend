package com.studpeerbackend.feature.teacher.gradebook.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AssignmentScoreDto {
    private Double score;
    private int reviewsCount;
    private String submissionStatus;
    private LocalDateTime submissionAt;
}