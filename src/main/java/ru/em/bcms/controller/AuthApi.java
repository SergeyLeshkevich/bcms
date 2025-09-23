package ru.em.bcms.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import ru.em.bcms.model.dto.auth.JwtRequest;
import ru.em.bcms.model.dto.auth.JwtResponse;

@Validated
@RequestMapping("/auth")
public interface AuthApi {

    @PostMapping("/login")
    JwtResponse login(@Validated @RequestBody final JwtRequest loginRequest);

    @PostMapping("/refresh")
    JwtResponse refresh(@RequestBody final String refreshToken);

    @PostMapping("/validate")
    ResponseEntity<JwtResponse> validate(@RequestBody final String token);
}
