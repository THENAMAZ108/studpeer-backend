package com.studpeerbackend.feature.auth.data;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class StudentCreationDTO {
    private UUID userId;
    private String university;
    private String faculty;
    private Integer course;
    private String stream;
    private String groupName;
}
