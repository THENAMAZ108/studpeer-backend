package com.studpeerbackend.feature.scheduler.invitation;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class InvitationExpiryService {

    private final InvitationSchedulerDAO schedulerDAO;

    @Transactional
    public void expireNow() {
        int updated = schedulerDAO.expirePendingInvitations();
        if (updated > 0) {
            log.info("Expired {} pending invitations", updated);
        }
    }
}
