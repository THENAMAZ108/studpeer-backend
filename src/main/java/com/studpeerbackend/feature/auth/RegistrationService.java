package com.studpeerbackend.feature.auth;

import com.studpeerbackend.exception.BusinessException;
import com.studpeerbackend.exception.ErrorCode;
import com.studpeerbackend.feature.auth.data.RegistrationRequest;
import com.studpeerbackend.feature.auth.data.RegistrationResultDTO;
import com.studpeerbackend.feature.auth.data.RoleType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class RegistrationService {

    private final RegistrationDAO registrationDAO;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public RegistrationResultDTO register(RegistrationRequest request) {
        validateEmail(request.getEmail());
        validateProfilePresence(request);

        var userEntity = registrationDAO.insertUser(
                RegistrationMapper.toUserCreationDTO(
                        request,
                        passwordEncoder.encode(request.getPassword())
                )
        );

        RoleType assignedRole = persistProfileAndRole(userEntity.getId(), request);

        return RegistrationResultDTO.builder()
                .userId(userEntity.getId())
                .role(assignedRole)
                .build();
    }

    private void validateEmail(String email) {
        if (registrationDAO.emailExists(email)) {
            throw new BusinessException(ErrorCode.EMAIL_ALREADY_TAKEN);
        }
    }

    private void validateProfilePresence(RegistrationRequest request) {
        switch (request.getRole()) {
            case STUDENT -> {
                if (request.getStudentProfile() == null) {
                    throw new BusinessException(ErrorCode.STUDENT_PROFILE_MISSING);
                }
            }
            case TEACHER -> {
                if (request.getTeacherProfile() == null) {
                    throw new BusinessException(ErrorCode.TEACHER_PROFILE_MISSING);
                }
            }
            default -> throw new BusinessException(ErrorCode.ROLE_NOT_SUPPORTED);
        }
    }

    private RoleType persistProfileAndRole(UUID userId, RegistrationRequest request) {
        return switch (request.getRole()) {
            case STUDENT -> {
                registrationDAO.insertStudentProfile(
                        RegistrationMapper.toStudentCreationDTO(userId, request.getStudentProfile())
                );
                registrationDAO.insertUserRole(userId, RoleType.STUDENT.name());
                yield RoleType.STUDENT;
            }
            case TEACHER -> {
                registrationDAO.insertTeacherProfile(
                        RegistrationMapper.toTeacherCreationDTO(userId, request.getTeacherProfile())
                );
                registrationDAO.insertUserRole(userId, RoleType.TEACHER.name());
                yield RoleType.TEACHER;
            }
        };
    }
}


