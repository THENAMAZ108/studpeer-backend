package com.studpeerbackend.feature.teacher.course.creation;

import com.studpeerbackend.db.entity.CourseEntity;
import com.studpeerbackend.feature.teacher.course.creation.data.CourseCreationDTO;
import com.studpeerbackend.feature.teacher.course.creation.data.CourseCreationRequest;
import com.studpeerbackend.feature.teacher.course.creation.data.CourseCreationResponse;
import lombok.experimental.UtilityClass;

import java.util.UUID;

@UtilityClass
public class CourseCreationMapper {

    public static CourseCreationResponse toResponse(CourseEntity entity) {
        return CourseCreationResponse.builder()
                .id(entity.getId())
                .title(entity.getTitle())
                .description(entity.getDescription())
                .createdBy(entity.getCreatedBy())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .isActive(entity.getIsActive())
                .build();
    }

    public static CourseCreationDTO toCourseCreationDTO(CourseCreationRequest request, UUID teacherId) {
        return CourseCreationDTO.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .createdBy(teacherId)
                .build();
    }
}
