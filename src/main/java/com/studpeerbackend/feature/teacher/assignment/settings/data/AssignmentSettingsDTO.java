package com.studpeerbackend.feature.teacher.assignment.settings.data;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class AssignmentSettingsDTO {
    private UUID assignmentId;
    private String title;
    private String description;
    private String evaluationCriteria;
    private LocalDateTime submissionDeadline;
    private LocalDateTime reviewDeadline;
    private Integer reviewsPerStudent;
    private Integer scoreMin;
    private Integer scoreMax;
}
