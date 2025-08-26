package com.studpeerbackend.feature.student.invitation.data;

import lombok.Data;

import java.util.UUID;

@Data
public class ParticipantCreationDTO {
    private UUID courseId;
    private UUID userId;
    private String fullName;
    private String educationalProgram;
    private Integer course;
    private String groupName;
}
