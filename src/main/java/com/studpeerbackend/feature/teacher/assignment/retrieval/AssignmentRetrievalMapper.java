package com.studpeerbackend.feature.teacher.assignment.retrieval;

import com.studpeerbackend.db.entity.AssignmentEntity;
import com.studpeerbackend.feature.teacher.assignment.retrieval.data.AssignmentRetrievalResponse;
import lombok.experimental.UtilityClass;

import java.util.List;

@UtilityClass
public class AssignmentRetrievalMapper {

    public static AssignmentRetrievalResponse toResponse(AssignmentEntity e) {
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

    public static List<AssignmentRetrievalResponse> toResponseList(List<AssignmentEntity> entities) {
        return entities.stream()
                .map(AssignmentRetrievalMapper::toResponse)
                .toList();
    }
}
