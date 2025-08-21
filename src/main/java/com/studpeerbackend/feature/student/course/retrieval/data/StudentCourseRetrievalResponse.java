package com.studpeerbackend.feature.student.course.retrieval.data;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class StudentCourseRetrievalResponse {
    private UUID id;
    private String title;
    private String description;
    private String teacherFullName;
}
