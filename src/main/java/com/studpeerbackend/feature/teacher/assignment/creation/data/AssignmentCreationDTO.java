package com.studpeerbackend.feature.teacher.assignment.creation.data;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class AssignmentCreationDTO {

    private UUID courseId;
    private String title;
    private String description;
    private UUID createdBy;
    private String stage;
}
