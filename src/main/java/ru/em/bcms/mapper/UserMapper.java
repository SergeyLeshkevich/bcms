package ru.em.bcms.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.em.bcms.model.dto.UserResponseDto;
import ru.em.bcms.model.entity.user.Role;
import ru.em.bcms.model.entity.user.User;

import java.util.Set;
import java.util.stream.Collectors;

@Mapper(config = MappersConfig.class)
public interface UserMapper {

    @Mapping(target = "roles", expression = "java(mapRolesToNames(user.getRoles()))")
    UserResponseDto toDto(User user);

    default Set<String> mapRolesToNames(Set<Role> roles) {
        return roles.stream()
                .map(Role::getName)
                .collect(Collectors.toSet());
    }
}

