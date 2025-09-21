package com.studpeerbackend.feature.student.submission.data;

import lombok.Data;

import java.util.UUID;

@Data
public class AssignmentSubmissionDTO {
    private UUID assignmentId;
    private UUID studentId;

    private String link;

    private String fileName;
    private String contentType;
    private byte[] fileData;
}
