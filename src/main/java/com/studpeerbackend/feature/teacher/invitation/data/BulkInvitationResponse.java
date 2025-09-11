package com.studpeerbackend.feature.teacher.invitation.data;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class BulkInvitationResponse {
    private int successCount;
    private List<InvitationCreationResponse> invitations;
}
