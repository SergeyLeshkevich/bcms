package ru.em.bcms.util.user;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.With;
import ru.em.bcms.model.dto.user.UserResponseDto;
import ru.em.bcms.util.TestBuilder;

import java.util.Set;

@With
@AllArgsConstructor
@NoArgsConstructor(staticName = "aUserResponse")
public class UserResponseTestBuilder implements TestBuilder<UserResponseDto> {

    private Long id = 1L;
    private String name = "John Doe";
    private boolean isArchived = false;
    private Set<String> roles = Set.of("USER");

    @Override
    public UserResponseDto build() {
        UserResponseDto dto = new UserResponseDto();
        dto.setId(id);
        dto.setName(name);
        dto.setArchived(isArchived);
        dto.setRoles(roles);
        return dto;
    }
}

