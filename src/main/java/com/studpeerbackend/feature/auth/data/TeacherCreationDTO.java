package com.studpeerbackend.feature.auth.data;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class TeacherCreationDTO {
    private UUID userId;
    private String position;
    private String organization;
    private String department;
}
