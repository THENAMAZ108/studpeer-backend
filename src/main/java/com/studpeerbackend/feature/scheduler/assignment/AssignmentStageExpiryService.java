package com.studpeerbackend.feature.scheduler.assignment;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AssignmentStageExpiryService {

    private final AssignmentSchedulerDAO schedulerDAO;

    @Transactional
    public void expireNow() {
        int toReview = schedulerDAO.moveSubmissionToReview();
        if (toReview > 0) {
            log.info("Moved {} assignments from SUBMISSION to REVIEW", toReview);
        }

        int toResult = schedulerDAO.moveReviewToResultOverview();
        if (toResult > 0) {
            log.info("Moved {} assignments from REVIEW to RESULT_OVERVIEW", toResult);
        }
    }
}
