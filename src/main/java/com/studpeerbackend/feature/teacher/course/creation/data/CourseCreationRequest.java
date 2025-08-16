package com.studpeerbackend.feature.teacher.course.creation.data;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class CourseCreationRequest {

    @NotEmpty
    private String title;

    @NotEmpty
    private String description;
}
