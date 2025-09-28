package com.studpeerbackend.feature.teacher.gradebook.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MetaDto {
    private UUID courseId;
    private String courseTitle;
    private LocalDateTime generatedAt;
    private String reportType;
    private List<UUID> assignmentsOrder;
}