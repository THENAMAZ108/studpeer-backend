package com.studpeerbackend.db.entity.course;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jdbi.v3.core.mapper.reflect.ColumnName;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CourseEntity {

    @ColumnName("id")
    private UUID id;

    @ColumnName("title")
    private String title;

    @ColumnName("description")
    private String description;

    @ColumnName("created_by")
    private UUID createdBy;

    @ColumnName("created_at")
    private LocalDateTime createdAt;

    @ColumnName("updated_at")
    private LocalDateTime updatedAt;

    @ColumnName("is_active")
    private Boolean isActive;
}
