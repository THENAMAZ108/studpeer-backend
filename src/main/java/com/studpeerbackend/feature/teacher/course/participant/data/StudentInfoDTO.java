package com.studpeerbackend.feature.teacher.course.participant.data;

import lombok.Data;
import org.jdbi.v3.core.mapper.reflect.ColumnName;

@Data
public final class StudentInfoDTO {

    @ColumnName("email")
    private String email;

    @ColumnName("full_name")
    private String fullName;

    @ColumnName("educational_program")
    private String educationalProgram;

    @ColumnName("course")
    private Integer course;

    @ColumnName("group_name")
    private String groupName;

    @ColumnName("status")
    private String status;
}
