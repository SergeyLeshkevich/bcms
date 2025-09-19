package ru.em.bcms.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ru.em.bcms.model.dto.UserRequestDto;
import ru.em.bcms.model.dto.UserResponseDto;

@RequestMapping("/api/users")
public interface UserApi {

    @PostMapping
    ResponseEntity<UserResponseDto> createUser(@Valid @RequestBody UserRequestDto dto);

    @PutMapping("/{id}")
    ResponseEntity<UserResponseDto> updateUser(@PathVariable Long id, @Valid @RequestBody UserRequestDto dto);

    @GetMapping("/{id}")
    ResponseEntity<UserResponseDto> getUserById(@PathVariable Long id);

    @GetMapping("/by-name")
    ResponseEntity<UserResponseDto> getUserByName(@RequestParam String name);

    @GetMapping
    ResponseEntity<Page<UserResponseDto>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy);

    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteUser(@PathVariable Long id);

    @PatchMapping("/{id}/archive")
    ResponseEntity<Void> archiveUser(@PathVariable Long id);
}
