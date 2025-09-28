package com.studpeerbackend.feature.teacher.gradebook.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ColumnDto {
    private String id;
    private String title;
    private String type;
}
