package com.studpeerbackend.feature.student.submission.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubmissionMetaResponse {
    private boolean hasFile;
    private String fileName;
    private String contentType;
    private String link;
}
