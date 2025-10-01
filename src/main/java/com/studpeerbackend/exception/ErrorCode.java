package com.studpeerbackend.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {
    //=== Registration errors ===
    EMAIL_ALREADY_TAKEN(HttpStatus.CONFLICT, "Пользователь с таким email уже зарегистрирован"),
    STUDENT_PROFILE_MISSING(HttpStatus.BAD_REQUEST, "Не заполнены данные профиля студента"),
    TEACHER_PROFILE_MISSING(HttpStatus.BAD_REQUEST, "Не заполнены данные профиля преподавателя"),
    ROLE_NOT_SUPPORTED(HttpStatus.BAD_REQUEST, "Указанный тип роли не поддерживается"),

    //=== course errors ===
    COURSE_ALREADY_EXISTS(HttpStatus.CONFLICT, "Курс с таким названием уже существует"),
    COURSE_NOT_FOUND(HttpStatus.NOT_FOUND, "Курс не найден"),

    //=== User access errors ===
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "Пользователь не найден"),
    USER_NOT_TEACHER(HttpStatus.FORBIDDEN, "Пользователь не имеет роли преподавателя"),
    COURSE_DOES_NOT_BELONG_TO_USER(HttpStatus.FORBIDDEN, "Курс не принадлежит пользователю"),

    //=== invitation errors ===
    EMAIL_BELONGS_TO_TEACHER(HttpStatus.CONFLICT, "Нельзя приглашать преподавателя или ассистента курса"),
    ALREADY_ENROLLED(HttpStatus.CONFLICT, "Пользователь уже записан на курс"),
    INVITATION_ALREADY_EXISTS_ACTIVE(HttpStatus.CONFLICT, "Активное приглашение уже существует"),
    INVITATION_NOT_FOUND(HttpStatus.NOT_FOUND, "Приглашение не найдено"),

    //=== assignment errors ===
    ASSIGNMENT_ALREADY_EXISTS(HttpStatus.CONFLICT, "Задание с таким названием уже существует"),
    DEADLINE_IN_PAST(HttpStatus.BAD_REQUEST, "Дедлайн не может быть в прошлом"),
    INVALID_REVIEW_DEADLINE(HttpStatus.BAD_REQUEST, "Крайний срок проверки должен быть позже срока загрузки"),
    INVALID_DEADLINE(HttpStatus.BAD_REQUEST, "Не указан дедлайн для задания"),
    ASSIGNMENT_NOT_FOUND(HttpStatus.NOT_FOUND, "Задание не найдено"),
    INVALID_STAGE_FOR_SUBMISSION_DEADLINE(HttpStatus.BAD_REQUEST, "Дедлайн загрузки можно менять только в этапе SUBMISSION"),
    INVALID_STAGE_FOR_REVIEW_DEADLINE(HttpStatus.BAD_REQUEST, "Дедлайн проверки можно менять только в этапе REVIEW"),

    //=== submission errors ===
    FILE_AND_LINK_BOTH_MISSING(HttpStatus.BAD_REQUEST, "Необходимо передать либо файл, либо ссылку"),
    FILE_AND_LINK_BOTH_PROVIDED(HttpStatus.BAD_REQUEST, "Нельзя одновременно отправлять и файл, и ссылку"),
    ASSIGNMENT_NOT_IN_SUBMISSION_STAGE(HttpStatus.BAD_REQUEST, "Нельзя сдавать работу – этап загрузки завершён или ещё не начат"),
    SUBMISSION_DEADLINE_PASSED(HttpStatus.BAD_REQUEST, "Крайний срок загрузки уже прошёл"),
    STUDENT_NOT_ENROLLED(HttpStatus.FORBIDDEN, "Студент не записан на этот курс"),
    FILE_PROCESSING_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "Ошибка обработки файла"),
    SUBMISSION_NOT_FOUND(HttpStatus.NOT_FOUND, "Сдача задания не найдена"),
    FILE_NOT_PROVIDED(HttpStatus.BAD_REQUEST, "В сдаче нет прикрепленного файла"),
    LINK_NOT_PROVIDED(HttpStatus.BAD_REQUEST, "В сдаче нет прикрепленной ссылки"),

    //=== review errors ===
    ASSIGNMENT_NOT_IN_REVIEW_STAGE(HttpStatus.BAD_REQUEST, "Нельзя оставлять ревью — этап проверки не начат или уже завершён"),
    REVIEW_DEADLINE_PASSED(HttpStatus.BAD_REQUEST, "Крайний срок проверки заданий уже прошёл"),
    REVIEW_NOT_ASSIGNED(HttpStatus.FORBIDDEN, "Эта работа не назначена вам для проверки"),
    INVALID_REVIEW_INPUT(HttpStatus.BAD_REQUEST, "Оценка и комментарий обязательны"),
    REVIEW_NOT_FOUND(HttpStatus.NOT_FOUND, "Ревью не найдено"),


    //=== Invalid request ===
    INVALID_REQUEST(HttpStatus.BAD_REQUEST, "Неверный запрос: "),

    //=== Internal server errors ===
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected internal error occurred");

    private final HttpStatus status;
    private final String message;

    ErrorCode(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
    }

    public String getCode() {
        return this.name();
    }
}
