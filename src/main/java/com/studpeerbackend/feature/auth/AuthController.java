package com.studpeerbackend.feature.auth;

import com.studpeerbackend.feature.auth.data.RegistrationRequest;
import com.studpeerbackend.feature.auth.data.RegistrationResultDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping(
            path = "/register",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<RegistrationResultDTO> register(@Valid @RequestBody RegistrationRequest request) {

        var resultDTO = authService.register(request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()                    // /api/auth/register
                .replacePath("/api/users/{id}")          // → /api/users/{id}
                .buildAndExpand(resultDTO.getUserId())
                .toUri();

        return ResponseEntity
                .created(location)
                .body(resultDTO);
    }
}


