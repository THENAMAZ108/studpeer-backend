package com.studpeerbackend.common.data;

import lombok.Data;
import org.jdbi.v3.core.mapper.reflect.ColumnName;

@Data
public final class UserProfile {

    @ColumnName("email")
    private String email;

    @ColumnName("full_name")
    private String fullName;
}
