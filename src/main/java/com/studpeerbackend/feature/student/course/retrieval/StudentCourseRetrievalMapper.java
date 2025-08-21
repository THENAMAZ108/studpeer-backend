package com.studpeerbackend.feature.student.course.retrieval;

import com.studpeerbackend.feature.student.course.retrieval.data.StudentCourseEntity;
import com.studpeerbackend.feature.student.course.retrieval.data.StudentCourseRetrievalResponse;
import lombok.experimental.UtilityClass;

import java.util.List;
import java.util.stream.Collectors;

@UtilityClass
public class StudentCourseRetrievalMapper {

    public static StudentCourseRetrievalResponse toResponse(StudentCourseEntity entity) {
        return StudentCourseRetrievalResponse.builder()
                .id(entity.getId())
                .title(entity.getTitle())
                .description(entity.getDescription())
                .teacherFullName(entity.getTeacherFullName())
                .build();
    }

    public static List<StudentCourseRetrievalResponse> toResponse(List<StudentCourseEntity> list) {
        return list.stream()
                .map(StudentCourseRetrievalMapper::toResponse)
                .collect(Collectors.toList());
    }
}
