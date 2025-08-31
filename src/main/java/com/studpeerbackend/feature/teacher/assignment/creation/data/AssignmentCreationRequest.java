package com.studpeerbackend.feature.teacher.assignment.creation.data;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AssignmentCreationRequest {

    @NotBlank
    private String title;

    @NotBlank
    private String description;

    @NotBlank
    private String evaluationCriteria;

    @NotNull
    @Future
    private LocalDateTime submissionDeadline;

    @NotNull
    @Future
    private LocalDateTime reviewDeadline;
}
