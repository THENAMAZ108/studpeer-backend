package com.studpeerbackend.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.studpeerbackend.common.CommonDAO;
import com.studpeerbackend.exception.BusinessException;
import com.studpeerbackend.exception.ErrorCode;
import com.studpeerbackend.security.data.LoginRequest;
import com.studpeerbackend.security.data.LoginResponse;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.io.IOException;

@Slf4j
public class JwtAuthenticationFilter extends UsernamePasswordAuthenticationFilter {

    private final JwtService jwtService;
    private final CommonDAO commonDAO;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public JwtAuthenticationFilter(AuthenticationManager authManager,
                                   JwtService jwtService,
                                   CommonDAO commonDAO) {
        super.setAuthenticationManager(authManager);
        setFilterProcessesUrl("/api/auth/login");
        this.jwtService = jwtService;
        this.commonDAO = commonDAO;
    }

    @Override
    public Authentication attemptAuthentication(HttpServletRequest request,
                                                HttpServletResponse response)
            throws AuthenticationException {
        try (var inputStream = request.getInputStream()) {
            LoginRequest dto = objectMapper.readValue(inputStream, LoginRequest.class);

            log.info("AUTH ATTEMPT : email={}, method={}, uri={}, client={}, payload={}",
                    dto.email(),
                    request.getMethod(),
                    request.getRequestURI(),
                    request.getRemoteAddr(),
                    objectMapper.writeValueAsString(dto)
            );

            var authToken = new UsernamePasswordAuthenticationToken(dto.email(), dto.password());
            return this.getAuthenticationManager().authenticate(authToken);

        } catch (IOException e) {
            throw new RuntimeException("Failed to parse login request", e);
        }
    }

    @Override
    protected void successfulAuthentication(HttpServletRequest request,
                                            HttpServletResponse response,
                                            FilterChain chain,
                                            Authentication authResult)
            throws IOException {
        var token = jwtService.generateToken(authResult);
        var email = authResult.getName();
        var userId = commonDAO.findUserIdByEmail(email)
                .orElseThrow(() -> {
                    log.warn("User with email={} not found", email);
                    return new BusinessException(ErrorCode.USER_NOT_FOUND);
                });
        var roles = commonDAO.findRoles(email).getFirst();
        var loginResponse = new LoginResponse(token, userId, email, roles);

        log.info("AUTH SUCCESS : email={}, userId={}, roles={}",
                email, userId, roles
        );

        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getWriter(), loginResponse);
    }

    @Override
    protected void unsuccessfulAuthentication(HttpServletRequest request,
                                              HttpServletResponse response,
                                              AuthenticationException failed)
            throws IOException {
        log.warn("AUTH FAILURE : method={}, uri={}, client={}, error={}",
                request.getMethod(),
                request.getRequestURI(),
                request.getRemoteAddr(),
                failed.getMessage()
        );

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getWriter(),
                new ErrorResponse("Authentication failed", failed.getMessage())
        );
    }

    private record ErrorResponse(String error, String message) {
    }
}
