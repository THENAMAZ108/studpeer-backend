package com.studpeerbackend.feature.scheduler;

import com.studpeerbackend.feature.scheduler.assignment.AssignmentStageExpiryService;
import com.studpeerbackend.feature.scheduler.invitation.InvitationExpiryService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

@Configuration
@EnableScheduling
@RequiredArgsConstructor
public class SchedulerConfig {

    private final AssignmentStageExpiryService assignmentStageExpiryService;
    private final InvitationExpiryService invitationExpiryService;

    @Scheduled(cron = "0 * * * * *")
    public void scheduleExpiry() {
        invitationExpiryService.expireNow();
        assignmentStageExpiryService.expireNow();

    }
}
