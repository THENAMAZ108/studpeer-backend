package com.studpeerbackend.feature.auth.data;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RegistrationRequest {

    @NotBlank
    @Email
    private String email;

    @NotBlank
    private String password;

    @NotBlank
    private String firstName;

    @NotBlank
    private String lastName;

    @NotNull
    private RoleType role;  // enum STUDENT, TEACHER

    @Valid
    private StudentProfileRequest studentProfile;

    @Valid
    private TeacherProfileRequest teacherProfile;

    @Data
    public static class StudentProfileRequest {

        private String university;
        private String faculty;
        private Integer course;
        private String stream;
        private String groupName;
    }

    @Data
    public static class TeacherProfileRequest {

        private String position;
        private String organization;
        private String department;
    }
}
