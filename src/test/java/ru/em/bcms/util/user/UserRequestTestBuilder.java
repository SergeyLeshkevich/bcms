package ru.em.bcms.util.user;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.With;
import ru.em.bcms.model.dto.user.UserRequestDto;
import ru.em.bcms.model.entity.user.Role;
import ru.em.bcms.util.TestBuilder;

import java.util.Set;

@With
@AllArgsConstructor
@NoArgsConstructor(staticName = "aUserRequest")
public class UserRequestTestBuilder implements TestBuilder<UserRequestDto> {

    private String name = "John Doe";
    private String password = "securePass123";
    private String passwordConfirmation = "securePass123";
    private Set<String> roles = Set.of(Role.ROLE_USER);

    @Override
    public UserRequestDto build() {
        UserRequestDto dto = new UserRequestDto();
        dto.setName(name);
        dto.setPassword(password);
        dto.setPasswordConfirmation(passwordConfirmation);
        dto.setRoles(roles);
        return dto;
    }
}

