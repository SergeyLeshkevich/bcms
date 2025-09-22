package ru.em.bcms.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import ru.em.bcms.model.dto.auth.JwtRequest;
import ru.em.bcms.model.dto.auth.JwtResponse;
import ru.em.bcms.model.entity.user.Role;
import ru.em.bcms.model.entity.user.User;
import ru.em.bcms.security.JwtTokenProvider;
import ru.em.bcms.service.AuthService;
import ru.em.bcms.service.UserInnerService;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserInnerService userService;
    private final JwtTokenProvider jwtTokenProvider;

    @Override
    public JwtResponse login(final JwtRequest loginRequest) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(), loginRequest.getPassword())
        );

        User user = userService.getByUsername(loginRequest.getUsername());

        JwtResponse jwtResponse = new JwtResponse();
        jwtResponse.setId(user.getId());
        jwtResponse.setUsername(user.getName());
        jwtResponse.setRoles(user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toSet()));
        jwtResponse.setAccessToken(jwtTokenProvider.createAccessToken(
                user.getId(), user.getName(), user.getRoles()));
        jwtResponse.setRefreshToken(jwtTokenProvider.createRefreshToken(
                user.getId(), user.getName()));

        log.info("Authentication successful");
        return jwtResponse;
    }

    @Override
    public JwtResponse refresh(final String refreshToken) {
        log.info("Token refresh requested");
        return jwtTokenProvider.refreshUserTokens(refreshToken);
    }

    @Override
    public JwtResponse validate(String token) {
        log.info("Token validation requested");
        return jwtTokenProvider.getJwtResponse(token);
    }
}

