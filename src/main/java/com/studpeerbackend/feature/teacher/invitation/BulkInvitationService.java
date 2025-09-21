package com.studpeerbackend.feature.teacher.invitation;

import com.studpeerbackend.common.CommonDAO;
import com.studpeerbackend.db.entity.InvitationEntity;
import com.studpeerbackend.exception.BulkValidationException;
import com.studpeerbackend.exception.BusinessException;
import com.studpeerbackend.exception.ErrorCode;
import com.studpeerbackend.feature.teacher.invitation.data.*;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.io.ByteOrderMark;
import org.apache.commons.io.input.BOMInputStream;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
@RequiredArgsConstructor
public class BulkInvitationService {

    private static final int MAX_ROWS = 500;

    private final CommonDAO commonDAO;
    private final InvitationService invitationService;
    private final Validator validator;

    @Transactional
    public BulkInvitationResponse bulkInvite(
            UUID courseId,
            MultipartFile file,
            String teacherEmail
    ) {
        UUID teacherId = commonDAO.findTeacherIdByEmail(teacherEmail)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        List<BulkInvitationRow> rows = new ArrayList<>();
        List<BulkValidationError> errors = new ArrayList<>();
        Set<String> seenEmails = new HashSet<>();

        try (
                BOMInputStream bomIn = new BOMInputStream(
                        file.getInputStream(), false, ByteOrderMark.UTF_8
                );
                Reader reader = new InputStreamReader(bomIn, StandardCharsets.UTF_8);
                CSVParser parser = CSVFormat.DEFAULT
                        .withDelimiter(';')
                        .withFirstRecordAsHeader()
                        .withIgnoreEmptyLines()
                        .withTrim()
                        .parse(reader)
        ) {
            if (parser.getHeaderMap().isEmpty()) {
                errors.add(new BulkValidationError(0, null, "CSV не содержит заголовков"));
            } else {
                int rowNum = 0;
                for (CSVRecord record : parser) {
                    rowNum++;
                    if (rowNum > MAX_ROWS) {
                        errors.add(new BulkValidationError(
                                rowNum, null,
                                "Превышен лимит в " + MAX_ROWS + " строк"
                        ));
                        break;
                    }

                    BulkInvitationRow row;
                    try {
                        row = new BulkInvitationRow();
                        row.setEmail(record.get("email"));
                        row.setFullName(record.get("fullName"));
                        row.setEducationalProgram(record.get("educationalProgram"));
                        row.setCourse(Integer.parseInt(record.get("course")));
                        row.setGroupName(record.get("groupName"));
                    } catch (Exception ex) {
                        errors.add(new BulkValidationError(
                                rowNum, null,
                                "Ошибка колонок или преобразования: " + ex.getMessage()
                        ));
                        continue;
                    }

                    Set<ConstraintViolation<BulkInvitationRow>> vs =
                            validator.validate(row);
                    for (var v : vs) {
                        errors.add(new BulkValidationError(
                                rowNum,
                                v.getPropertyPath().toString(),
                                v.getMessage()
                        ));
                    }

                    String lower = row.getEmail().toLowerCase();
                    if (!seenEmails.add(lower)) {
                        errors.add(new BulkValidationError(
                                rowNum, "email",
                                "Дублирующий email в файле"
                        ));
                    }

                    rows.add(row);
                }

                if (rows.isEmpty() && errors.isEmpty()) {
                    errors.add(new BulkValidationError(
                            0, null,
                            "Пустой файл или отсутствуют данные"
                    ));
                }
            }

        } catch (IOException ioe) {
            throw new BulkValidationException(
                    "Ошибка чтения CSV",
                    List.of(new BulkValidationError(0, null, ioe.getMessage()))
            );
        }

        if (!errors.isEmpty()) {
            throw new BulkValidationException("Ошибки валидации CSV", errors);
        }

        List<InvitationCreationResponse> created = new ArrayList<>();
        for (BulkInvitationRow row : rows) {
            InvitationCreationRequest req = new InvitationCreationRequest();
            req.setCourseId(courseId);
            req.setEmail(row.getEmail());
            req.setFullName(row.getFullName());
            req.setEducationalProgram(row.getEducationalProgram());
            req.setCourse(row.getCourse());
            req.setGroupName(row.getGroupName());

            InvitationEntity entity = invitationService
                    .createInvitationInternal(courseId, req, teacherId);
            created.add(InvitationMapper.toResponse(entity));
        }

        return new BulkInvitationResponse(created.size(), created);
    }
}
