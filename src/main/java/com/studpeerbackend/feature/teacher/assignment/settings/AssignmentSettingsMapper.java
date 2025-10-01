package com.studpeerbackend.feature.teacher.assignment.settings;

import com.studpeerbackend.db.entity.AssignmentEntity;
import com.studpeerbackend.feature.teacher.assignment.retrieval.data.AssignmentRetrievalResponse;

public class AssignmentSettingsMapper {
    public static AssignmentRetrievalResponse toRetrievalResponse(AssignmentEntity e) {
        return AssignmentRetrievalResponse.builder()
                .id(e.getId())
                .title(e.getTitle())
                .description(e.getDescription())
                .evaluationCriteria(e.getEvaluationCriteria())
                .createdAt(e.getCreatedAt())
                .submissionDeadline(e.getSubmissionDeadline())
                .reviewDeadline(e.getReviewDeadline())
                .stage(e.getStage())
                .reviewsPerStudent(e.getReviewsPerStudent())
                .scoreMin(e.getScoreMin())
                .scoreMax(e.getScoreMax())
                .build();
    }
}
