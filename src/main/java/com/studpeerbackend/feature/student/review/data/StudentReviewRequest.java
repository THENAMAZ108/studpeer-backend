package com.studpeerbackend.feature.student.review.data;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class StudentReviewRequest {
    @NotNull
    @Min(0)
    @Max(100)
    private Integer grade;

    @NotBlank
    private String comment;
}