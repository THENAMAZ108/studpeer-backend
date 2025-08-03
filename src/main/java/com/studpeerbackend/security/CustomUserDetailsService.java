package com.studpeerbackend.security;

import com.studpeerbackend.common.CommonDAO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final AuthUserDAO authUserDAO;
    private final CommonDAO commonDAO;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // 1) Достаём хэш пароля
        String passwordHash = authUserDAO.findPasswordHash(email);
        if (passwordHash == null) {
            throw new UsernameNotFoundException("User not found: " + email);
        }

        // 2) Достаём роли из БД
        List<String> roles = commonDAO.findRoles(email);

        // 3) Мапим в SimpleGrantedAuthority с префиксом ROLE_
        List<SimpleGrantedAuthority> authorities = roles.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                .collect(Collectors.toList());

        // 4) Возвращаем стандартный Spring UserDetails
        return User.builder()
                .username(email)
                .password(passwordHash)
                .authorities(authorities)
                .accountExpired(false)
                .accountLocked(false)
                .credentialsExpired(false)
                .disabled(false)
                .build();
    }
}
