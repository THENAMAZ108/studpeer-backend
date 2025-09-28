package com.studpeerbackend.feature.teacher.gradebook.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GradebookResponse {
    private MetaDto meta;
    private List<ColumnDto> columns;
    private List<GradebookRowDto> rows;
    private AggregatesDto aggregates;
}