package com.studpeerbackend.feature.teacher.submission.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubmissionFileResponse {

    private String fileName;
    private String contentType;
    private byte[] data;
}
