package com.studpeerbackend.feature.teacher.course;

import com.studpeerbackend.feature.teacher.course.creation.CourseCreationService;
import com.studpeerbackend.feature.teacher.course.creation.data.CourseCreationRequest;
import com.studpeerbackend.feature.teacher.course.creation.data.CourseCreationResponse;
import com.studpeerbackend.feature.teacher.course.participant.CourseParticipantService;
import com.studpeerbackend.feature.teacher.course.participant.data.CourseParticipantResponseDTO;
import com.studpeerbackend.feature.teacher.course.retrieval.CourseRetrievalService;
import com.studpeerbackend.feature.teacher.course.retrieval.data.CourseRetrievalResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/teacher")
@RequiredArgsConstructor
public class CourseController {

    private final CourseCreationService courseService;
//    private final CourseEditService courseEditService;
private final CourseRetrievalService courseRetrievalService;
//    private final CourseDeletionService courseDeletionService;
private final CourseParticipantService participantService;

    @PostMapping("/course")
    public ResponseEntity<CourseCreationResponse> create(@RequestBody @Valid CourseCreationRequest request,
                                                         Authentication authentication) {
        var email = authentication.getName();

        var result = courseService.createCourse(request, email);
        return ResponseEntity.ok().body(result);
    }

//    @PutMapping("/course")
//    public ResponseEntity<CourseEditResultDTO> edit(@RequestBody @Valid CourseEditRequest request) {
//        return null;
//    }

    @GetMapping("/course/{courseId}")
    public ResponseEntity<CourseRetrievalResponse> get(@PathVariable UUID courseId,
                                                       Authentication authentication) {
        var email = authentication.getName();

        var result = courseRetrievalService.getById(courseId, email);
        return ResponseEntity.ok().body(result);
    }

    @GetMapping("/course")
    public ResponseEntity<List<CourseRetrievalResponse>> getAll(Authentication authentication) {
        var email = authentication.getName();

        var result = courseRetrievalService.getAll(email);
        return ResponseEntity.ok().body(result);
    }

//    @DeleteMapping("/course/{id}")
//    public ResponseEntity<Void> delete(@PathVariable Long id) {
//        return null;
//    }

    @GetMapping("/course/{courseId}/students")
    public ResponseEntity<List<CourseParticipantResponseDTO>> listStudents(@PathVariable UUID courseId,
                                                                           Authentication authentication) {
        var email = authentication.getName();

        var students = participantService.listStudents(courseId, email);
        return ResponseEntity.ok(students);
    }
}
