package com.studpeerbackend.feature.teacher.gradebook.data;

import lombok.Data;

import java.util.UUID;

@Data
public class AssignmentBrief {
    private UUID assignmentId;
    private String title;
}
