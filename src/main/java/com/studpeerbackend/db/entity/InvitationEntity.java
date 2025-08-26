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
public class InvitationEntity {

    @ColumnName("id")
    private UUID id;

    @ColumnName("course_id")
    private UUID courseId;

    @ColumnName("invited_by")
    private UUID invitedBy;

    @ColumnName("email")
    private String email;

    @ColumnName("status")
    private String status;

    @ColumnName("full_name")
    private String fullName;

    @ColumnName("educational_program")
    private String educationalProgram;

    @ColumnName("course")
    private Integer course;

    @ColumnName("group_name")
    private String groupName;

    @ColumnName("created_at")
    private LocalDateTime createdAt;

    @ColumnName("updated_at")
    private LocalDateTime updatedAt;

    @ColumnName("expires_at")
    private LocalDateTime expiresAt;
}
