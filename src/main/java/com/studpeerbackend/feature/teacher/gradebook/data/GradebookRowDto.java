package com.studpeerbackend.feature.teacher.gradebook.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GradebookRowDto {
    private UUID studentId;
    private String fullName;
    private String email;
    private String group;
    private String educationalProgram;
    private Integer course;
    private int completedAssignmentsCount;
    private int missingAssignmentsCount;
    private Double finalScoreRaw;
    private Map<UUID, AssignmentScoreDto> assignmentScores;
}
