package com.studpeerbackend.db.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jdbi.v3.core.mapper.reflect.ColumnName;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AssignmentEntity {

    @ColumnName("id")
    private UUID id;

    @ColumnName("course_id")
    private UUID courseId;

    @ColumnName("title")
    private String title;

    @ColumnName("description")
    private String description;

    @ColumnName("evaluation_criteria")
    private String evaluationCriteria;

    @ColumnName("created_by")
    private UUID createdBy;

    @ColumnName("created_at")
    private LocalDateTime createdAt;

    @ColumnName("updated_at")
    private LocalDateTime updatedAt;

    @ColumnName("submission_deadline")
    private LocalDateTime submissionDeadline;

    @ColumnName("review_deadline")
    private LocalDateTime reviewDeadline;

    @ColumnName("stage")
    private String stage;

    @ColumnName("reviews_per_student")
    private Integer reviewsPerStudent;

    @ColumnName("score_min")
    private Integer scoreMin;

    @ColumnName("score_max")
    private Integer scoreMax;
}
