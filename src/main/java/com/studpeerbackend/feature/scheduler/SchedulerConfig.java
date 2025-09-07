package com.studpeerbackend.feature.scheduler;

import com.studpeerbackend.feature.scheduler.invitation.InvitationExpiryService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

@Configuration
@EnableScheduling
@RequiredArgsConstructor
public class SchedulerConfig {

    private final InvitationExpiryService expiryService;

    @Scheduled(cron = "0 * * * * *")
    public void scheduleExpiry() {
        expiryService.expireNow();
    }
}
