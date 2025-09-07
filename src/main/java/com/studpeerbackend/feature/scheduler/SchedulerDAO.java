package com.studpeerbackend.feature.scheduler;

import org.jdbi.v3.spring.JdbiRepository;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;

@JdbiRepository
public interface SchedulerDAO {

    @SqlUpdate("""
            UPDATE invitation
               SET status = 'EXPIRED',
                   updated_at = now()
             WHERE status = 'PENDING'
               AND expires_at <= now()
            """)
    int expirePendingInvitations();
}
