package com.studpeerbackend.feature.teacher.assignment.creation;

import com.studpeerbackend.db.entity.AssignmentEntity;
import com.studpeerbackend.feature.teacher.assignment.creation.data.AssignmentCreationDTO;
import com.studpeerbackend.feature.teacher.assignment.creation.data.AssignmentCreationRequest;
import com.studpeerbackend.feature.teacher.assignment.creation.data.AssignmentCreationResponse;
import lombok.experimental.UtilityClass;

import java.util.UUID;

@UtilityClass
public class AssignmentCreationMapper {

    public static AssignmentCreationResponse toCreationResponse(AssignmentEntity entity) {
        return AssignmentCreationResponse.builder()
                .id(entity.getId())
                .courseId(entity.getCourseId())
                .title(entity.getTitle())
                .description(entity.getDescription())
                .evaluationCriteria(entity.getEvaluationCriteria())
                .createdAt(entity.getCreatedAt())
                .submissionDeadline(entity.getSubmissionDeadline())
                .reviewDeadline(entity.getReviewDeadline())
                .stage(entity.getStage())
                .build();
    }

    public static AssignmentCreationDTO toCreationDto(AssignmentCreationRequest request, UUID teacherId, UUID courseId) {
        return AssignmentCreationDTO.builder()
                .courseId(courseId)
                .title(request.getTitle())
                .description(request.getDescription())
                .evaluationCriteria(request.getEvaluationCriteria())
                .createdBy(teacherId)
                .submissionDeadline(request.getSubmissionDeadline())
                .reviewDeadline(request.getReviewDeadline())
                .build();
    }
}
