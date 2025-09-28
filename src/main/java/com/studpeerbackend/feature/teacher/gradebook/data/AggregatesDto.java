package com.studpeerbackend.feature.teacher.gradebook.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AggregatesDto {
    private Map<UUID, Double> assignmentAverages;
    private Double overallAverage;
    private int studentsCount;
    private int submittedCount;
}