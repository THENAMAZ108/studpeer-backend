package com.studpeerbackend.common;

import org.jdbi.v3.spring.JdbiRepository;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.statement.SqlQuery;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@JdbiRepository
public interface CommonDAO {

    @SqlQuery("SELECT id FROM users WHERE email = :email")
    Optional<UUID> findUserIdByEmail(@Bind("email") String email);

    @SqlQuery("""
              SELECT r.name
                FROM role r
                JOIN user_role ur ON r.id = ur.role_id
                JOIN users u ON u.id = ur.user_id
               WHERE u.email = :email
            """)
    List<String> findRoles(@Bind("email") String email);
}
