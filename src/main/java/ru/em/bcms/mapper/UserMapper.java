package ru.em.bcms.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.springframework.security.crypto.password.PasswordEncoder;
import ru.em.bcms.model.dto.user.UserRequestDto;
import ru.em.bcms.model.dto.user.UserResponseDto;
import ru.em.bcms.model.entity.user.Role;
import ru.em.bcms.model.entity.user.User;

import java.util.Set;
import java.util.stream.Collectors;

@Mapper(config = MappersConfig.class)
public interface UserMapper {

    @Mapping(target = "roles", expression = "java(mapRolesToNames(user.getRoles()))")
    UserResponseDto toDto(User user);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "isArchived", constant = "true")
    @Mapping(target = "password", expression = "java(passwordEncoder.encode(dto.getPassword()))")
    @Mapping(target = "name", source = "dto.name")
    @Mapping(target = "roles", source = "roles")
    User toEntity(UserRequestDto dto, PasswordEncoder passwordEncoder, Set<Role> roles);

    @Mapping(target = "archived", constant = "true")
    @Mapping(target = "password", expression = "java(password)")
    @Mapping(target = "roles", source = "roles")
    User merge(@MappingTarget User user, UserRequestDto request, String password, Set<Role> roles);

    default Set<String> mapRolesToNames(Set<Role> roles) {
        return roles.stream()
                .map(Role::getName)
                .collect(Collectors.toSet());
    }
}


