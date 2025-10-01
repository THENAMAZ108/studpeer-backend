package com.studpeerbackend.feature.teacher.assignment.settings;

import com.studpeerbackend.common.CommonDAO;
import com.studpeerbackend.db.entity.AssignmentEntity;
import com.studpeerbackend.exception.BusinessException;
import com.studpeerbackend.exception.ErrorCode;
import com.studpeerbackend.feature.teacher.assignment.retrieval.data.AssignmentRetrievalResponse;
import com.studpeerbackend.feature.teacher.assignment.settings.data.AssignmentSettingsDTO;
import com.studpeerbackend.feature.teacher.assignment.settings.data.AssignmentSettingsRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AssignmentSettingsService {

    private final CommonDAO commonDAO;
    private final AssignmentSettingsDAO settingsDAO;

    /**
     * Update assignment settings.
     * - Treat null in request as "do not change".
     * - Validate only fields that were provided.
     * - Apply stage-based permissions:
     * SUBMISSION: both submissionDeadline and reviewDeadline can be changed
     * REVIEW: only reviewDeadline can be changed; submissionDeadline change is forbidden
     * - Ensure final deadlines consistency: review > submission and none in past.
     */
    @Transactional
    public AssignmentRetrievalResponse updateAssignmentSettings(
            UUID courseId,
            UUID assignmentId,
            AssignmentSettingsRequest request,
            String teacherEmail
    ) {
        var teacherId = commonDAO.findUserIdByEmail(teacherEmail)
                .orElseThrow(() -> {
                    log.warn("User with email={} not found", teacherEmail);
                    return new BusinessException(ErrorCode.USER_NOT_FOUND);
                });

        ensureCourseOwnedByUser(courseId, teacherId);

        AssignmentEntity existing = loadExistingAssignmentOrThrow(assignmentId);

        // Title uniqueness only if changed
        if (request.getTitle() != null && !existing.getTitle().equals(request.getTitle())) {
            ensureTitleUniqueForCourse(request.getTitle(), courseId);
        }

        // Prepare proposed effective deadlines:
        // if request field == null => keep existing
        LocalDateTime proposedSubmission = request.getSubmissionDeadline() != null
                ? request.getSubmissionDeadline()
                : existing.getSubmissionDeadline();

        LocalDateTime proposedReview = request.getReviewDeadline() != null
                ? request.getReviewDeadline()
                : existing.getReviewDeadline();

        // Stage rules: determine whether user attempts to change submission/review
        boolean changesSubmission = request.getSubmissionDeadline() != null
                && !equalsNullable(existing.getSubmissionDeadline(), request.getSubmissionDeadline());

        boolean changesReview = request.getReviewDeadline() != null
                && !equalsNullable(existing.getReviewDeadline(), request.getReviewDeadline());

        // Permission checks based on current stage
        String currentStage = existing.getStage() == null ? "" : existing.getStage().toUpperCase();

        if (changesSubmission) {
            if (!"SUBMISSION".equals(currentStage)) {
                log.warn("Attempt to change submissionDeadline in stage {} for assignment {}", currentStage, assignmentId);
                throw new BusinessException(ErrorCode.INVALID_STAGE_FOR_SUBMISSION_DEADLINE);
            }
            validateNotInPast(request.getSubmissionDeadline());
        }

        if (changesReview) {
            if (!"SUBMISSION".equals(currentStage) && !"REVIEW".equals(currentStage)) {
                // if neither SUBMISSION nor REVIEW — disallow changing review
                log.warn("Attempt to change reviewDeadline in invalid stage {} for assignment {}", currentStage, assignmentId);
                throw new BusinessException(ErrorCode.INVALID_STAGE_FOR_REVIEW_DEADLINE);
            }
            // additionally: if current stage == REVIEW it's allowed; if SUBMISSION it's also allowed per requirement
            validateNotInPast(request.getReviewDeadline());
        }

        // Consistency: only validate pair using effective values (existing for unchanged fields)
        validateDeadlinesConsistency(proposedSubmission, proposedReview);

        // Build DTO: set effective values (if request field null -> existing value)
        var dto = AssignmentSettingsDTO.builder()
                .assignmentId(assignmentId)
                .title(request.getTitle() != null ? request.getTitle().trim() : existing.getTitle())
                .description(request.getDescription() != null ? request.getDescription() : existing.getDescription())
                .evaluationCriteria(request.getEvaluationCriteria() != null ? request.getEvaluationCriteria() : existing.getEvaluationCriteria())
                .submissionDeadline(proposedSubmission)
                .reviewDeadline(proposedReview)
                .reviewsPerStudent(request.getReviewsPerStudent() != null ? request.getReviewsPerStudent() : existing.getReviewsPerStudent())
                .scoreMin(request.getScoreMin() != null ? request.getScoreMin() : existing.getScoreMin())
                .scoreMax(request.getScoreMax() != null ? request.getScoreMax() : existing.getScoreMax())
                .build();

        AssignmentEntity updated;
        try {
            updated = settingsDAO.updateAssignment(dto);
        } catch (Exception ex) {
            log.error("Error updating assignment settings", ex);
            throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR);
        }

        return AssignmentSettingsMapper.toRetrievalResponse(updated);
    }

    // ---------- private helpers ----------

    private void ensureCourseOwnedByUser(UUID courseId, UUID teacherId) {
        boolean owned = commonDAO.isCourseOwnedByUser(courseId, teacherId)
                .orElseThrow(() -> new BusinessException(ErrorCode.COURSE_NOT_FOUND));
        if (!owned) {
            throw new BusinessException(ErrorCode.COURSE_DOES_NOT_BELONG_TO_USER);
        }
    }

    private AssignmentEntity loadExistingAssignmentOrThrow(UUID assignmentId) {
        Optional<AssignmentEntity> existingOpt = settingsDAO.findById(assignmentId);
        if (existingOpt.isEmpty()) {
            log.warn("Assignment not found: {}", assignmentId);
            throw new BusinessException(ErrorCode.ASSIGNMENT_NOT_FOUND);
        }
        return existingOpt.get();
    }

    private void ensureTitleUniqueForCourse(String title, UUID courseId) {
        if (Boolean.TRUE.equals(settingsDAO.titleExistsForCourse(title, courseId))) {
            log.warn("Teacher already has an assignment for course titled '{}'", title);
            throw new BusinessException(ErrorCode.ASSIGNMENT_ALREADY_EXISTS);
        }
    }

    private void validateNotInPast(LocalDateTime dt) {
        if (dt == null) return;
        if (dt.isBefore(LocalDateTime.now())) {
            throw new BusinessException(ErrorCode.DEADLINE_IN_PAST);
        }
    }

    private void validateDeadlinesConsistency(LocalDateTime submission, LocalDateTime review) {
        // If either is null -> invalid for final consistency: require both exist
        if (submission == null || review == null) {
            throw new BusinessException(ErrorCode.INVALID_DEADLINE);
        }
        if (!review.isAfter(submission)) {
            throw new BusinessException(ErrorCode.INVALID_REVIEW_DEADLINE);
        }
    }

    private static boolean equalsNullable(LocalDateTime a, LocalDateTime b) {
        if (a == null && b == null) return true;
        if (a == null || b == null) return false;
        return a.equals(b);
    }
}
