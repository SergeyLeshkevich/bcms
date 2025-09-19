package ru.em.bcms.controller.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import ru.em.bcms.controller.UserApi;
import ru.em.bcms.model.dto.UserRequestDto;
import ru.em.bcms.model.dto.UserResponseDto;
import ru.em.bcms.service.UserService;

@RestController
@RequiredArgsConstructor
public class UserController implements UserApi {

    private final UserService userService;

    @Override
    public ResponseEntity<UserResponseDto> createUser(UserRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createUser(dto));
    }

    @Override
    public ResponseEntity<UserResponseDto> updateUser(Long id, UserRequestDto dto) {
        return ResponseEntity.ok(userService.updateUser(id, dto));
    }

    @Override
    public ResponseEntity<UserResponseDto> getUserById(Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @Override
    public ResponseEntity<UserResponseDto> getUserByName(String name) {
        return ResponseEntity.ok(userService.getUserByName(name));
    }

    @Override
    public ResponseEntity<Page<UserResponseDto>> getAllUsers(int page, int size, String sortBy) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));
        return ResponseEntity.ok(userService.getAllUsers(pageable));
    }

    @Override
    public ResponseEntity<Void> deleteUser(Long id) {
        userService.archiveUser(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<Void> archiveUser(Long id) {
        userService.archiveUser(id);
        return ResponseEntity.noContent().build();
    }
}


