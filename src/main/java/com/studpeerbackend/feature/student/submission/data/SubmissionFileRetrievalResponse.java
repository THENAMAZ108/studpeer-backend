package com.studpeerbackend.feature.student.submission.data;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SubmissionFileRetrievalResponse {

    private String fileName;
    private String contentType;
    private byte[] data;
}
