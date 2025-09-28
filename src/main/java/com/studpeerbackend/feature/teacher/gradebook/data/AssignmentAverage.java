package com.studpeerbackend.feature.teacher.gradebook.data;

import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
public class AssignmentAverage {
    private UUID assignmentId;
    private BigDecimal assignmentAvg;
}