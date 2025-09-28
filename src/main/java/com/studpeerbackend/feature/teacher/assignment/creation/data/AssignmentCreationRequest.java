package com.studpeerbackend.feature.teacher.assignment.creation.data;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AssignmentCreationRequest {

    @NotBlank
    private String title;

    @NotBlank
    private String description;
}
