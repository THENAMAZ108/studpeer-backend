package com.studpeerbackend.feature.student.submission;

import com.studpeerbackend.common.CommonDAO;
import com.studpeerbackend.db.entity.AssignmentEntity;
import com.studpeerbackend.exception.BusinessException;
import com.studpeerbackend.exception.ErrorCode;
import com.studpeerbackend.feature.student.submission.data.AssignmentSubmissionDTO;
import com.studpeerbackend.feature.student.submission.data.SubmissionFileRetrievalResponse;
import com.studpeerbackend.feature.student.submission.data.SubmissionLinkRetrievalResponse;
import com.studpeerbackend.feature.student.submission.data.SubmissionMetaResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class StudentSubmissionService {

    private final CommonDAO commonDAO;
    private final StudentSubmissionDAO submissionDAO;

    @Transactional(readOnly = true)
    public SubmissionLinkRetrievalResponse downloadSubmissionLink(
            UUID courseId,
            UUID assignmentId,
            String studentEmail
    ) {
        UUID studentId = commonDAO.findStudentIdByEmail(studentEmail)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        submissionDAO.getAssignmentByCourseAndAssignment(courseId, assignmentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ASSIGNMENT_NOT_FOUND));

        boolean enrolled = commonDAO.isStudentEnrolledInCourse(courseId, studentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.COURSE_NOT_FOUND));
        if (!enrolled) {
            throw new BusinessException(ErrorCode.STUDENT_NOT_ENROLLED);
        }

        AssignmentSubmissionDTO sub = submissionDAO
                .findByAssignmentAndStudent(assignmentId, studentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.SUBMISSION_NOT_FOUND));

        if (sub.getLink() == null || sub.getLink().isBlank()) {
            throw new BusinessException(ErrorCode.LINK_NOT_PROVIDED);
        }

        return new SubmissionLinkRetrievalResponse(sub.getLink());
    }

    @Transactional(readOnly = true)
    public SubmissionFileRetrievalResponse downloadSubmissionFile(
            UUID courseId,
            UUID assignmentId,
            String studentEmail
    ) {
        var studentId = commonDAO.findStudentIdByEmail(studentEmail)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        submissionDAO.getAssignmentByCourseAndAssignment(courseId, assignmentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ASSIGNMENT_NOT_FOUND));

        var enrolled = commonDAO.isStudentEnrolledInCourse(courseId, studentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.COURSE_NOT_FOUND));
        if (!enrolled) {
            throw new BusinessException(ErrorCode.STUDENT_NOT_ENROLLED);
        }

        var submission = submissionDAO
                .findByAssignmentAndStudent(assignmentId, studentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.SUBMISSION_NOT_FOUND));

        if (submission.getFileName() == null || submission.getFileData() == null) {
            throw new BusinessException(ErrorCode.FILE_NOT_PROVIDED);
        }

        return new SubmissionFileRetrievalResponse(
                submission.getFileName(),
                submission.getContentType(),
                submission.getFileData()
        );
    }

    @Transactional
    public void submitAssignment(
            UUID courseId,
            UUID assignmentId,
            String studentEmail,
            MultipartFile file,
            String link
    ) {
        var studentId = resolveStudentId(studentEmail);
        var assignmentEntity = fetchAssignment(courseId, assignmentId);

        validateStage(assignmentEntity);
        validateDeadline(assignmentEntity.getSubmissionDeadline());
        ensureEnrolled(courseId, studentId);

        validateFileOrLink(file, link);

        var dto = mapToDto(assignmentId, studentId, file, link);
        try {
            submissionDAO.upsertSubmission(dto);
        } catch (DataAccessException ex) {
            log.error("Error upserting submission", ex);
            throw new BusinessException(ErrorCode.FILE_PROCESSING_ERROR);
        }
    }

    @Transactional(readOnly = true)
    public SubmissionMetaResponse getSubmissionMeta(UUID courseId, UUID assignmentId, String studentEmail) {
        UUID studentId = commonDAO.findStudentIdByEmail(studentEmail)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        // Убедимся, что задание существует
        submissionDAO.getAssignmentByCourseAndAssignment(courseId, assignmentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ASSIGNMENT_NOT_FOUND));

        boolean enrolled = commonDAO.isStudentEnrolledInCourse(courseId, studentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.COURSE_NOT_FOUND));
        if (!enrolled) {
            throw new BusinessException(ErrorCode.STUDENT_NOT_ENROLLED);
        }

        var opt = submissionDAO.findByAssignmentAndStudent(assignmentId, studentId);
        if (opt.isEmpty()) {
            // нет записи сдачи
            return new SubmissionMetaResponse(false, null, null, null);
        }

        var sub = opt.get();
        boolean hasFile = sub.getFileData() != null && sub.getFileName() != null;
        String fileName = sub.getFileName();
        String contentType = sub.getContentType();
        String link = sub.getLink();

        return new SubmissionMetaResponse(hasFile, fileName, contentType, link);
    }

    private UUID resolveStudentId(String email) {
        return commonDAO.findStudentIdByEmail(email)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
    }

    private AssignmentEntity fetchAssignment(UUID courseId, UUID assignmentId) {
        return submissionDAO.getAssignmentByCourseAndAssignment(courseId, assignmentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ASSIGNMENT_NOT_FOUND));
    }

    private void validateStage(AssignmentEntity assignment) {
        if (!"SUBMISSION".equals(assignment.getStage())) {
            throw new BusinessException(ErrorCode.ASSIGNMENT_NOT_IN_SUBMISSION_STAGE);
        }
    }

    private void validateDeadline(LocalDateTime submissionDeadline) {
        if (submissionDeadline.isBefore(LocalDateTime.now())) {
            throw new BusinessException(ErrorCode.SUBMISSION_DEADLINE_PASSED);
        }
    }

    private void ensureEnrolled(UUID courseId, UUID studentId) {
        var enrolled = commonDAO.isStudentEnrolledInCourse(courseId, studentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.COURSE_NOT_FOUND));
        if (!enrolled) {
            throw new BusinessException(ErrorCode.STUDENT_NOT_ENROLLED);
        }
    }

    private void validateFileOrLink(MultipartFile file, String link) {
        boolean hasFile = file != null && !file.isEmpty();
        boolean hasLink = link != null && !link.isBlank();

        if (!hasFile && !hasLink) {
            throw new BusinessException(ErrorCode.FILE_AND_LINK_BOTH_MISSING);
        }
        if (hasFile && hasLink) {
            throw new BusinessException(ErrorCode.FILE_AND_LINK_BOTH_PROVIDED);
        }
    }

    private AssignmentSubmissionDTO mapToDto(
            UUID assignmentId,
            UUID studentId,
            MultipartFile file,
            String link
    ) {
        var dto = new AssignmentSubmissionDTO();
        dto.setAssignmentId(assignmentId);
        dto.setStudentId(studentId);

        if (file != null && !file.isEmpty()) {
            try {
                dto.setFileName(file.getOriginalFilename());
                dto.setContentType(file.getContentType());
                dto.setFileData(file.getBytes());
            } catch (IOException e) {
                throw new BusinessException(ErrorCode.FILE_PROCESSING_ERROR);
            }
        } else {
            dto.setLink(link.trim());
        }

        return dto;
    }
}
