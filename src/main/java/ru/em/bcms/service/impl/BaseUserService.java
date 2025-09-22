package ru.em.bcms.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.em.bcms.exception.EntityNotFoundException;
import ru.em.bcms.mapper.UserMapper;
import ru.em.bcms.model.dto.user.UserRequestDto;
import ru.em.bcms.model.dto.user.UserResponseDto;
import ru.em.bcms.model.entity.user.Role;
import ru.em.bcms.model.entity.user.User;
import ru.em.bcms.repository.RoleRepository;
import ru.em.bcms.repository.UserRepository;
import ru.em.bcms.service.UserInnerService;
import ru.em.bcms.service.UserViewService;

import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;


@Slf4j
@Service
@RequiredArgsConstructor
public class BaseUserService implements UserViewService, UserInnerService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;

    @Override
    @Transactional
    public UserResponseDto createUser(UserRequestDto dto) {
        validatePasswordConfirmation(dto);
        if (userRepository.existsByName(dto.getName())) {
            throw new IllegalArgumentException("Username already exists");
        }
        Set<Role> roles = resolveRoles(dto.getRoles());
        User user = userMapper.toEntity(dto, passwordEncoder, roles);
        User saved = userRepository.save(user);
        log.info("Created user: {}", saved.getName());
        return userMapper.toDto(saved);
    }

    @Override
    @Transactional
    public UserResponseDto updateUser(Long id, UserRequestDto dto) {
        User user = getByIdEntity(id);
        validatePasswordConfirmation(dto);
        String encodedPassword = passwordEncoder.encode(dto.getPassword());
        Set<Role> roles = resolveRoles(dto.getRoles());
        user = userMapper.merge(user, dto, encodedPassword, roles);
        User updated = userRepository.save(user);
        log.info("Updated user: {}", updated.getName());
        return userMapper.toDto(updated);
    }

    @Override
    public UserResponseDto getById(Long id) {
        return userMapper.toDto(getByIdEntity(id));
    }

    @Override
    public UserResponseDto getUserByName(String name) {
        return userMapper.toDto(getByUsername(name));
    }

    @Override
    public Page<UserResponseDto> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(userMapper::toDto);
    }

    @Override
    public void archiveUser(Long id) {
        User user = getByIdEntity(id);
        user.setArchived(true);
        userRepository.save(user);
        log.info("Archived user: {}", user.getName());
    }

    @Override
    public User getById(long id) {
        return getByIdEntity(id);
    }

    @Override
    public User getByUsername(String username) {
        return userRepository.findByName(username)
                .orElseThrow(() -> EntityNotFoundException.of(User.class, username));
    }

    private User getByIdEntity(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> EntityNotFoundException.of(User.class, id));
    }

    private void validatePasswordConfirmation(UserRequestDto dto) {
        if (!Objects.equals(dto.getPassword(), dto.getPasswordConfirmation())) {
            throw new IllegalArgumentException("Password and confirmation do not match");
        }
    }

    private Set<Role> resolveRoles(Set<String> names) {
        if (names == null || names.isEmpty()) {
            return Set.of(roleRepository.findByName(Role.ROLE_USER)
                    .orElseThrow(() -> new IllegalArgumentException("Default role not found")));
        }
        return names.stream()
                .map(name -> roleRepository.findByName(name)
                        .orElseThrow(() -> new IllegalArgumentException("Role not found: " + name)))
                .collect(Collectors.toSet());
    }
}

