package ru.em.bcms.util.user;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.With;
import ru.em.bcms.model.entity.user.Role;
import ru.em.bcms.model.entity.user.User;
import ru.em.bcms.util.TestBuilder;

import java.util.Set;

@With
@AllArgsConstructor
@NoArgsConstructor(staticName = "aUser")
public class UserTestBuilder implements TestBuilder<User> {

    private Long id = 1L;
    private String name = "John Doe";
    private String password = "securePass123";
    private String passwordConfirmation = "securePass123";
    private boolean isArchived = false;
    private Set<Role> roles = Set.of(RoleTestBuilder.aRole().build());

    @Override
    public User build() {
        return User.builder()
                .id(id)
                .name(name)
                .password(password)
                .passwordConfirmation(passwordConfirmation)
                .isArchived(isArchived)
                .roles(roles)
                .build();
    }
}

