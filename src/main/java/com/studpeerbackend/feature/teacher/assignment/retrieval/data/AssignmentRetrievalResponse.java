package com.studpeerbackend.feature.teacher.assignment.retrieval.data;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class AssignmentRetrievalResponse {
    private UUID id;
    private String title;
    private String description;
    private String evaluationCriteria;
    private LocalDateTime createdAt;
    private LocalDateTime submissionDeadline;
    private LocalDateTime reviewDeadline;
    private String stage;
    private Integer reviewsPerStudent;
    private Integer scoreMin;
    private Integer scoreMax;
}
