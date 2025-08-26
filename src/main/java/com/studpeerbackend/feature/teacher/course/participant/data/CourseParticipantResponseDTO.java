package com.studpeerbackend.feature.teacher.course.participant.data;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class CourseParticipantResponseDTO {
    private UUID userId;
    private String email;

    private String fullName;
    private String educationalProgram;
    private Integer course;
    private String groupName;

    private boolean enrolled;
    private boolean canInvite;
}
