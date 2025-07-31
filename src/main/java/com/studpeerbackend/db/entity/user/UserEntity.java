package com.studpeerbackend.db.entity.user;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jdbi.v3.core.mapper.reflect.ColumnName;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserEntity {

    @ColumnName("id")
    UUID id;

    @ColumnName("email")
    String email;

    @ColumnName("password_hash")
    String passwordHash;

    @ColumnName("first_name")
    String firstName;

    @ColumnName("last_name")
    String lastName;

    @ColumnName("role")
    Boolean enabled;

    @ColumnName("locked")
    Boolean locked;

    @ColumnName("created_at")
    LocalDateTime createdAt;

    @ColumnName("updated_at")
    LocalDateTime updatedAt;
}

