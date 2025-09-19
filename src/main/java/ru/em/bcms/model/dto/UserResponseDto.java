package ru.em.bcms.model.dto;

import lombok.Data;

import java.util.Set;

@Data
public class UserResponseDto {

    private Long id;

    private String name;

    private boolean isArchived;

    private Set<String> roles;
}

