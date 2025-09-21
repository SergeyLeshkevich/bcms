package ru.em.bcms.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ru.em.bcms.model.dto.user.UserRequestDto;
import ru.em.bcms.model.dto.user.UserResponseDto;

public interface UserService {
    UserResponseDto createUser(UserRequestDto dto);

    UserResponseDto updateUser(Long id, UserRequestDto dto);

    UserResponseDto getUserById(Long id);

    UserResponseDto getUserByName(String name);

    Page<UserResponseDto> getAllUsers(Pageable pageable);

    void archiveUser(Long id);
}

