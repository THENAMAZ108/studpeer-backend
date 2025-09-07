package com.studpeerbackend.feature.teacher.submission;

import com.studpeerbackend.common.CommonDAO;
import com.studpeerbackend.db.entity.AssignmentEntity;
import com.studpeerbackend.exception.BusinessException;
import com.studpeerbackend.exception.ErrorCode;
import com.studpeerbackend.feature.teacher.assignment.retrieval.AssignmentRetrievalDAO;
import com.studpeerbackend.feature.teacher.submission.data.SubmissionFileResponse;
import com.studpeerbackend.feature.teacher.submission.data.SubmissionOverviewResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SubmissionService {

    private final CommonDAO commonDAO;
    private final AssignmentRetrievalDAO assignmentDAO;
    private final SubmissionDAO submissionDAO;

    @Transactional(readOnly = true)
    public List<SubmissionOverviewResponse> listSubmissions(
            UUID courseId,
            UUID assignmentId,
            String teacherEmail
    ) {
        var teacherId = commonDAO.findUserIdByEmail(teacherEmail)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        boolean owns = commonDAO.isCourseOwnedByUser(courseId, teacherId)
                .orElseThrow(() -> new BusinessException(ErrorCode.COURSE_NOT_FOUND));
        if (!owns) {
            throw new BusinessException(ErrorCode.COURSE_DOES_NOT_BELONG_TO_USER);
        }

        var assignment = assignmentDAO
                .getByCourseAndAssignment(courseId, assignmentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ASSIGNMENT_NOT_FOUND));

        return submissionDAO.findAllByAssignment(assignment.getId());
    }

    @Transactional(readOnly = true)
    public SubmissionFileResponse downloadStudentFile(
            UUID courseId,
            UUID assignmentId,
            UUID studentId,
            String teacherEmail
    ) {
        UUID teacherId = commonDAO.findUserIdByEmail(teacherEmail)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        boolean owns = commonDAO.isCourseOwnedByUser(courseId, teacherId)
                .orElseThrow(() -> new BusinessException(ErrorCode.COURSE_NOT_FOUND));
        if (!owns) {
            throw new BusinessException(ErrorCode.COURSE_DOES_NOT_BELONG_TO_USER);
        }

        AssignmentEntity assignment = assignmentDAO
                .getByCourseAndAssignment(courseId, assignmentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ASSIGNMENT_NOT_FOUND));

        var enrolled = commonDAO.isStudentEnrolledInCourse(courseId, studentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.COURSE_NOT_FOUND));
        if (!enrolled) {
            throw new BusinessException(ErrorCode.STUDENT_NOT_ENROLLED);
        }

        SubmissionFileResponse fileResp = submissionDAO
                .findFileByAssignmentAndStudent(assignmentId, studentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.SUBMISSION_NOT_FOUND));

        if (fileResp.getFileName() == null || fileResp.getData() == null) {
            throw new BusinessException(ErrorCode.FILE_NOT_PROVIDED);
        }

        return fileResp;
    }
}
