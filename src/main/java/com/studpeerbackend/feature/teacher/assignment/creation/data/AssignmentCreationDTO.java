package com.studpeerbackend.feature.teacher.assignment.creation.data;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class AssignmentCreationDTO {

    private UUID courseId;
    private String title;
    private String description;
    private String evaluationCriteria;
    private UUID createdBy;
    private LocalDateTime submissionDeadline;
    private LocalDateTime reviewDeadline;
    private String stage;
}
