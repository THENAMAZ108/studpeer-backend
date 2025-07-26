package com.studpeerbackend.rest;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.Instant;

@Data
@AllArgsConstructor
public class ApiError {
    private Instant timestamp;
    private int     status;
    private String  code;       // теперь это имя enum
    private String  message;
    private String  path;
}
