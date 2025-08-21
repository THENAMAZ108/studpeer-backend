package com.studpeerbackend.common.data;

import lombok.Data;
import org.jdbi.v3.core.mapper.reflect.ColumnName;

import java.util.UUID;

@Data
public class UserIdAndEmail {

    @ColumnName("email")
    private String email;

    @ColumnName("id")
    private UUID id;
}
