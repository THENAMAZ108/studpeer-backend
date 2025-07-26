package com.studpeerbackend.feature.teacher.data;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/teacher")
@RequiredArgsConstructor
public class TeacherLolController {

    @GetMapping("/lol")
    public ResponseEntity<String> register() {

        return ResponseEntity.ok("lol");
    }
}
