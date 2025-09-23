package ru.em.bcms.controller.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;
import ru.em.bcms.controller.AuthApi;
import ru.em.bcms.model.dto.auth.JwtRequest;
import ru.em.bcms.model.dto.auth.JwtResponse;
import ru.em.bcms.service.AuthService;

@Validated
@RestController
@RequiredArgsConstructor
public class AuthController implements AuthApi {

    private final AuthService authService;

    public JwtResponse login(JwtRequest loginRequest) {
        return authService.login(loginRequest);
    }

    public JwtResponse refresh(String refreshToken) {
        return authService.refresh(refreshToken);
    }

    public ResponseEntity<JwtResponse> validate(String token) {
        return ResponseEntity
                .status(200)
                .body(authService.validate(token));
    }
}
