package com.studpeerbackend.feature.scheduler.assignment;

import org.jdbi.v3.spring.JdbiRepository;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;

@JdbiRepository
public interface AssignmentSchedulerDAO {

    @SqlUpdate("""
            UPDATE assignment
               SET stage = 'REVIEW',
                   updated_at = now()
             WHERE stage = 'SUBMISSION'
               AND submission_deadline IS NOT NULL
               AND submission_deadline <= now()
            """)
    int moveSubmissionToReview();

    @SqlUpdate("""
            UPDATE assignment
               SET stage = 'RESULT_OVERVIEW',
                   updated_at = now()
             WHERE stage = 'REVIEW'
               AND review_deadline IS NOT NULL
               AND review_deadline <= now()
            """)
    int moveReviewToResultOverview();
}
