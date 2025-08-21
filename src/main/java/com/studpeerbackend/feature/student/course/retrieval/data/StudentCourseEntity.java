package com.studpeerbackend.feature.student.course.retrieval.data;

import lombok.Data;
import org.jdbi.v3.core.mapper.reflect.ColumnName;

import java.util.UUID;

@Data
public class StudentCourseEntity {
    @ColumnName("id")
    private UUID id;
    @ColumnName("title")
    private String title;
    @ColumnName("description")
    private String description;
    @ColumnName("teacher_full_name")
    private String teacherFullName;
}