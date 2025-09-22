package ru.em.bcms.service;


import ru.em.bcms.model.dto.auth.JwtRequest;
import ru.em.bcms.model.dto.auth.JwtResponse;

public interface AuthService {

    JwtResponse login(JwtRequest loginRequest);

    JwtResponse refresh(String refreshToken);

    JwtResponse validate(String token);
}
