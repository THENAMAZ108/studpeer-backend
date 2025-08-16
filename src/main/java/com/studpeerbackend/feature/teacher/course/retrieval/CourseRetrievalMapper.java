package com.studpeerbackend.feature.teacher.course.retrieval;

import com.studpeerbackend.db.entity.CourseEntity;
import com.studpeerbackend.feature.teacher.course.retrieval.data.CourseRetrievalResponse;
import lombok.experimental.UtilityClass;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@UtilityClass
public class CourseRetrievalMapper {

    public static List<CourseRetrievalResponse> toResponse(List<CourseEntity> entities) {
        if (entities == null || entities.isEmpty()) {
            return Collections.emptyList();
        }

        return entities.stream()
                .map(CourseRetrievalMapper::toResponse)
                .collect(Collectors.toList());
    }

    public static CourseRetrievalResponse toResponse(CourseEntity courseEntity) {
        return CourseRetrievalResponse.builder()
                .id(courseEntity.getId())
                .title(courseEntity.getTitle())
                .description(courseEntity.getDescription())
                .createdBy(courseEntity.getCreatedBy())
                .createdAt(courseEntity.getCreatedAt())
                .updatedAt(courseEntity.getUpdatedAt())
                .isActive(courseEntity.getIsActive())
                .build();
    }
}
