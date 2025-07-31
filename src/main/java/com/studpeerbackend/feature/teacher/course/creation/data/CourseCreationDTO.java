package com.studpeerbackend.feature.teacher.course.creation.data;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class CourseCreationDTO {

    private String title;
    private String description;
    private UUID createdBy;
}
