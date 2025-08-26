package com.studpeerbackend.feature.student.invitation.data;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class InvitationResponseRequest {

    @NotNull
    private Boolean accepted;
}
