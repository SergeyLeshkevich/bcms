package ru.em.bcms.service.impl;

import lombok.RequiredArgsConstructor;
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
import ru.em.bcms.service.UserService;

import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class BaseUserService implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;

    @Override
    @Transactional
    public UserResponseDto createUser(UserRequestDto dto) {
        validatePasswordConfirmation(dto);
        Set<Role> roles = resolveRoles(dto.getRoles());
        User user = userMapper.toEntity(dto, passwordEncoder, roles);
        return userMapper.toDto(userRepository.save(user));
    }

    @Override
    @Transactional
    public UserResponseDto updateUser(Long id, UserRequestDto dto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> EntityNotFoundException.of(User.class, id));
        validatePasswordConfirmation(dto);
        String encodedPassword = passwordEncoder.encode(dto.getPassword());
        Set<Role> roles = resolveRoles(dto.getRoles());
        user = userMapper.merge(user, dto, encodedPassword, roles);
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
