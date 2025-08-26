package com.studpeerbackend.feature.student.invitation.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentInvitationResponse {
    private UUID id;
    private String courseTitle;
    private String courseDescription;
    private String teacherFullName;
}

