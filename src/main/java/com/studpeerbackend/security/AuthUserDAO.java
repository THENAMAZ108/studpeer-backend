package com.studpeerbackend.security;

import org.jdbi.v3.spring.JdbiRepository;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.statement.SqlQuery;

@JdbiRepository
public interface AuthUserDAO {
    @SqlQuery("SELECT password_hash FROM users WHERE email = :email")
    String findPasswordHash(@Bind("email") String email);
}

