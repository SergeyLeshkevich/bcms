package ru.em.bcms.service;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.security.crypto.password.PasswordEncoder;
import ru.em.bcms.exception.EntityNotFoundException;
import ru.em.bcms.exception.NoAuthorizationException;
import ru.em.bcms.mapper.UserMapper;
import ru.em.bcms.model.dto.user.UserRequestDto;
import ru.em.bcms.model.dto.user.UserResponseDto;
import ru.em.bcms.model.entity.user.Role;
import ru.em.bcms.model.entity.user.User;
import ru.em.bcms.repository.RoleRepository;
import ru.em.bcms.repository.UserRepository;
import ru.em.bcms.security.JwtTokenProvider;
import ru.em.bcms.service.impl.BaseUserService;
import ru.em.bcms.util.JwtResponseTestBuilder;
import ru.em.bcms.util.user.RoleTestBuilder;
import ru.em.bcms.util.user.UserRequestTestBuilder;
import ru.em.bcms.util.user.UserResponseTestBuilder;
import ru.em.bcms.util.user.UserTestBuilder;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
class BaseUserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UserMapper userMapper;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private HttpServletRequest request;

    @InjectMocks private BaseUserService userService;

    @Test
    void testCreateUserShouldPersistAndReturnDto() {
        UserRequestDto dto = UserRequestTestBuilder.aUserRequest().build();
        Role role = RoleTestBuilder.aRole().build();
        Set<Role> roles = Set.of(role);
        User user = UserTestBuilder.aUser().withRoles(roles).build();
        User saved = UserTestBuilder.aUser().withId(99L).withRoles(roles).build();
        UserResponseDto response = UserResponseTestBuilder.aUserResponse().withId(99L).build();

        when(userRepository.existsByName(dto.getName())).thenReturn(false);
        when(roleRepository.findByName(Role.ROLE_USER)).thenReturn(Optional.of(role));
        when(userMapper.toEntity(dto, passwordEncoder, roles)).thenReturn(user);
        when(userRepository.save(user)).thenReturn(saved);
        when(userMapper.toDto(saved)).thenReturn(response);

        UserResponseDto result = userService.createUser(dto);

        assertThat(result).isEqualTo(response);
        verify(userRepository).existsByName(dto.getName());
        verify(roleRepository).findByName(Role.ROLE_USER);
        verify(userMapper).toEntity(dto, passwordEncoder, roles);
        verify(userRepository).save(user);
        verify(userMapper).toDto(saved);
    }

    @Test
    void testCreateUserShouldThrowWhenNameExists() {
        UserRequestDto dto = UserRequestTestBuilder.aUserRequest().build();
        when(userRepository.existsByName(dto.getName())).thenReturn(true);

        assertThatThrownBy(() -> userService.createUser(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Username already exists");
    }

    @Test
    void testCreateUserShouldThrowWhenPasswordMismatch() {
        UserRequestDto dto = UserRequestTestBuilder.aUserRequest()
                .withPassword("pass1")
                .withPasswordConfirmation("pass2")
                .build();

        assertThatThrownBy(() -> userService.createUser(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Password and confirmation do not match");
    }

    @Test
    void testUpdateUserShouldMergeAndReturnDto() {
        Long userId = 1L;
        UserRequestDto dto = UserRequestTestBuilder.aUserRequest().build();
        User existing = UserTestBuilder.aUser().withId(userId).build();
        Role role = RoleTestBuilder.aRole().build();
        Set<Role> roles = Set.of(role);
        String encoded = "encodedPass";
        User merged = UserTestBuilder.aUser().withId(userId).withPassword(encoded).withRoles(roles).build();
        UserResponseDto response = UserResponseTestBuilder.aUserResponse().withId(userId).build();

        when(userRepository.findById(userId)).thenReturn(Optional.of(existing));
        when(passwordEncoder.encode(dto.getPassword())).thenReturn(encoded);
        when(roleRepository.findByName(Role.ROLE_USER)).thenReturn(Optional.of(role));
        when(userMapper.merge(existing, dto, encoded, roles)).thenReturn(merged);
        when(userRepository.save(merged)).thenReturn(merged);
        when(userMapper.toDto(merged)).thenReturn(response);

        UserResponseDto result = userService.updateUser(userId, dto);

        assertThat(result).isEqualTo(response);
    }

    @Test
    void testGetByIdShouldReturnMappedDto() {
        Long userId = 1L;
        User user = UserTestBuilder.aUser().withId(userId).build();
        UserResponseDto response = UserResponseTestBuilder.aUserResponse().withId(userId).build();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userMapper.toDto(user)).thenReturn(response);

        UserResponseDto result = userService.getById(userId);

        assertThat(result).isEqualTo(response);
    }

    @Test
    void testGetUserByNameShouldReturnMappedDto() {
        String name = "John Doe";
        User user = UserTestBuilder.aUser().withName(name).build();
        UserResponseDto response = UserResponseTestBuilder.aUserResponse().withName(name).build();

        when(userRepository.findByName(name)).thenReturn(Optional.of(user));
        when(userMapper.toDto(user)).thenReturn(response);

        UserResponseDto result = userService.getUserByName(name);

        assertThat(result).isEqualTo(response);
    }

    @Test
    void testGetAllUsersShouldReturnMappedPage() {
        Pageable pageable = PageRequest.of(0, 10);
        User user = UserTestBuilder.aUser().build();
        UserResponseDto dto = UserResponseTestBuilder.aUserResponse().build();
        Page<User> page = new PageImpl<>(List.of(user));

        when(userRepository.findAll(pageable)).thenReturn(page);
        when(userMapper.toDto(user)).thenReturn(dto);

        Page<UserResponseDto> result = userService.getAllUsers(pageable);

        assertThat(result.getContent()).containsExactly(dto);
    }

    @Test
    void testArchiveUserShouldSetArchivedTrue() {
        Long userId = 1L;
        User user = UserTestBuilder.aUser().withId(userId).withArchived(false).build();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);

        userService.archiveUser(userId);

        assertThat(user.isArchived()).isTrue();
        verify(userRepository).save(user);
    }

    @Test
    void testGetUserIdFromContextShouldExtractTokenAndReturnId() {
        String token = "jwt.token.value";
        Long expectedId = 1L;

        when(request.getHeader(HttpHeaders.AUTHORIZATION)).thenReturn("Bearer " + token);
        when(jwtTokenProvider.getJwtResponse(token)).thenReturn(JwtResponseTestBuilder.aJwtResponse().build());

        Long result = userService.getUserIdFromContext(request);

        assertThat(result).isEqualTo(expectedId);
    }

    @Test
    void testGetUserIdFromContextShouldThrowWhenHeaderMissing() {
        when(request.getHeader(HttpHeaders.AUTHORIZATION)).thenReturn(null);

        assertThatThrownBy(() -> userService.getUserIdFromContext(request))
                .isInstanceOf(NoAuthorizationException.class)
                .hasMessage("Missing authorization header");
    }

    @Test
    void testGetUserIdFromContextShouldThrowWhenHeaderInvalid() {
        when(request.getHeader(HttpHeaders.AUTHORIZATION)).thenReturn("InvalidToken");

        assertThatThrownBy(() -> userService.getUserIdFromContext(request))
                .isInstanceOf(NoAuthorizationException.class)
                .hasMessage("Invalid authorization header format");
    }

    @Test
    void testGetByUsernameShouldThrowWhenNotFound() {
        String name = "ghost";
        when(userRepository.findByName(name)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getByUsername(name))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("User with ghost not found");
    }

    @Test
    void testGetByIdShouldThrowWhenNotFound() {
        Long id = 999L;
        when(userRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getById(id))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("User with 999 not found");
    }
}

