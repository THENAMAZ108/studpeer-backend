package com.studpeerbackend.common;

import org.jdbi.v3.spring.JdbiRepository;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.statement.SqlQuery;

import java.util.Optional;
import java.util.UUID;

@JdbiRepository
public interface CommonDAO {

    @SqlQuery("SELECT id FROM users WHERE email = :email")
    Optional<UUID> findUserIdByEmail(@Bind("email") String email);
}
