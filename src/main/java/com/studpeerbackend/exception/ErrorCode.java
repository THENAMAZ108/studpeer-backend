package com.studpeerbackend.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {
    EMAIL_ALREADY_TAKEN(HttpStatus.CONFLICT, "Пользователь с таким email уже зарегистрирован"),
    STUDENT_PROFILE_MISSING(HttpStatus.BAD_REQUEST, "Не заполнены данные профиля студента"),
    TEACHER_PROFILE_MISSING(HttpStatus.BAD_REQUEST, "Не заполнены данные профиля преподавателя"),
    ROLE_NOT_SUPPORTED(HttpStatus.BAD_REQUEST, "Указанный тип роли не поддерживается");

    private final HttpStatus status;
    private final String message;

    ErrorCode(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
    }

    /**
     * Возвращает код ошибки — просто имя enum’а.
     * Можно вызывать getCode() вместо name(), если нужно.
     */
    public String getCode() {
        return this.name();
    }
}
