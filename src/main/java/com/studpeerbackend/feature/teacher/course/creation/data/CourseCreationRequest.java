package com.studpeerbackend.feature.teacher.course.creation.data;

import lombok.Data;

import java.util.UUID;

@Data
public class CourseCreationRequest {

    private String title;
    private String description;
    private UUID createdBy;
}
