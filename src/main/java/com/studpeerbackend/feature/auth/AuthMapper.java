package com.studpeerbackend.feature.auth;

import com.studpeerbackend.feature.auth.data.*;
import lombok.experimental.UtilityClass;

import java.time.LocalDateTime;
import java.util.UUID;

@UtilityClass
public class AuthMapper {

    public static UserCreationDTO toUserCreationDTO(RegistrationRequest request, String passwordHash) {
        var now = LocalDateTime.now();
        return UserCreationDTO.builder()
                .email(request.getEmail())
                .passwordHash(passwordHash)
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    public static StudentCreationDTO toStudentCreationDTO(UUID userId, RegistrationRequest.StudentProfileRequest profile) {
        if (profile == null) {
            throw new IllegalArgumentException("Отсутствуют данные studentProfile");
        }
        return StudentCreationDTO.builder()
                .userId(userId)
                .university(profile.getUniversity())
                .faculty(profile.getFaculty())
                .course(profile.getCourse())
                .stream(profile.getStream())
                .groupName(profile.getGroupName())
                .build();
    }

    public static TeacherCreationDTO toTeacherCreationDTO(UUID userId, RegistrationRequest.TeacherProfileRequest profile) {
        if (profile == null) {
            throw new IllegalArgumentException("Отсутствуют данные teacherProfile");
        }
        return TeacherCreationDTO.builder()
                .userId(userId)
                .position(profile.getPosition())
                .organization(profile.getOrganization())
                .department(profile.getDepartment())
                .build();
    }
}
