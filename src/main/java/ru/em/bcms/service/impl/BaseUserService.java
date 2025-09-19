package ru.em.bcms.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.em.bcms.exception.EntityNotFoundException;
import ru.em.bcms.mapper.UserMapper;
import ru.em.bcms.model.dto.UserRequestDto;
import ru.em.bcms.model.dto.UserResponseDto;
import ru.em.bcms.model.entity.user.User;
import ru.em.bcms.repository.UserRepository;
import ru.em.bcms.service.UserService;

import java.util.Objects;


@Service
@RequiredArgsConstructor
public class BaseUserService implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    @Override
    @Transactional
    public UserResponseDto createUser(UserRequestDto dto) {
        validatePasswordConfirmation(dto);

        User user = userMapper.toEntity(dto, passwordEncoder);
        return userMapper.toDto(userRepository.save(user));
    }

    @Override
    @Transactional
    public UserResponseDto updateUser(Long id, UserRequestDto dto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> EntityNotFoundException.of(User.class, id));
        validatePasswordConfirmation(dto);
        String encodedPassword = passwordEncoder.encode(dto.getPassword());
        user = userMapper.merge(user, dto, encodedPassword);

        return userMapper.toDto(userRepository.save(user));
    }

    @Override
    public UserResponseDto getUserById(Long id) {
        return userMapper.toDto(userRepository.findById(id)
                .orElseThrow(() -> EntityNotFoundException.of(User.class, id)));
    }

    @Override
    public UserResponseDto getUserByName(String name) {
        return userMapper.toDto(userRepository.findByName(name)
                .orElseThrow(() -> EntityNotFoundException.of(User.class, name)));
    }

    @Override
    public Page<UserResponseDto> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(userMapper::toDto);
    }

    @Override
    public void archiveUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> EntityNotFoundException.of(User.class, id));
        user.setArchived(true);
        userRepository.save(user);
    }

    private void validatePasswordConfirmation(UserRequestDto dto) {
        if (!Objects.equals(dto.getPassword(), dto.getPasswordConfirmation())) {
            throw new IllegalArgumentException("Password and confirmation do not match");
        }
    }
}
