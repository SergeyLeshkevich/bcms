package ru.em.bcms.util.user;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.With;
import ru.em.bcms.model.entity.user.Role;
import ru.em.bcms.util.TestBuilder;

@With
@AllArgsConstructor
@NoArgsConstructor(staticName = "aRole")
public class RoleTestBuilder implements TestBuilder<Role> {

    private Long id = 1L;
    private String name = "USER";

    @Override
    public Role build() {
        return new Role(id, name);
    }
}
