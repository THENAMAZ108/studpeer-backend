package com.studpeerbackend.feature.teacher.assignment.settings.data;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AssignmentSettingsRequest {
    @NotBlank
    @Size(min = 3, max = 255)
    private String title;

    private String description;

    private String evaluationCriteria;

    private LocalDateTime submissionDeadline;
    private LocalDateTime reviewDeadline;

    private String stage;

    @Min(1)
    @Max(5)
    private Integer reviewsPerStudent;

    @Min(0)
    private Integer scoreMin;

    private Integer scoreMax;
}
