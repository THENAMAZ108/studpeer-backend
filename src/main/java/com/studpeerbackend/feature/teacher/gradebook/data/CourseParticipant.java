package com.studpeerbackend.feature.teacher.gradebook.data;

import lombok.Data;

import java.util.UUID;

@Data
public class CourseParticipant {
    private UUID studentId;
    private String fullName;
    private String email;
    private String groupName;
    private String educationalProgram;
    private Integer course;
}
