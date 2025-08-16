package com.studpeerbackend.feature.auth.data;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder(toBuilder = true)
public class RegistrationResponse {
    private UUID userId;
    private RoleType role;
}
