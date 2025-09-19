package ru.em.bcms.mapper;

import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.springframework.security.crypto.password.PasswordEncoder;
import ru.em.bcms.model.dto.UserRequestDto;
import ru.em.bcms.model.dto.UserResponseDto;
import ru.em.bcms.model.entity.user.Role;
import ru.em.bcms.model.entity.user.User;
import ru.em.bcms.repository.RoleRepository;

import java.util.Set;
import java.util.stream.Collectors;

@Mapper(config = MappersConfig.class)
public interface UserMapper {

    @Mapping(target = "roles", expression = "java(mapRolesToNames(user.getRoles()))")
    UserResponseDto toDto(User user);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "archived", constant = "true")
    @Mapping(target = "password", expression = "java(passwordEncoder.encode(dto.getPassword()))")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "roles", expression = "java(mapRolesToNames(dto.getRoles()))")
    User toEntity(UserRequestDto dto, PasswordEncoder passwordEncoder);

    @Mapping(target = "roles", expression = "java(mapRoleNamesToEntities(dto.getRoles(), roleRepository))")
    User toEntity(UserRequestDto dto, @Context RoleRepository roleRepository, @Context PasswordEncoder passwordEncoder);

    default Set<Role> mapRoleNamesToEntities(Set<String> names, RoleRepository roleRepository) {
        if (names == null || names.isEmpty()) {
            return Set.of(roleRepository.findByName(Role.ROLE_USER)
                    .orElseThrow(() -> new IllegalArgumentException("Default role not found")));
        }
        return names.stream()
                .map(name -> roleRepository.findByName(name)
                        .orElseThrow(() -> new IllegalArgumentException("Role not found: " + name)))
                .collect(Collectors.toSet());
    }


    default Set<String> mapRolesToNames(Set<Role> roles) {
        return roles.stream()
                .map(Role::getName)
                .collect(Collectors.toSet());
    }
}

