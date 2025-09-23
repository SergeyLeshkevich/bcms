package ru.em.bcms.util;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.With;
import ru.em.bcms.model.dto.auth.JwtResponse;

import java.util.Set;

@With
@AllArgsConstructor
@NoArgsConstructor(staticName = "aJwtResponse")
public class JwtResponseTestBuilder implements TestBuilder<JwtResponse> {

    private long id = 1L;
    private String username = "john.doe";
    private Set<String> roles = Set.of("ROLE_USER");
    private String accessToken = "access-token-xyz";
    private String refreshToken = "refresh-token-abc";

    @Override
    public JwtResponse build() {
        JwtResponse dto = new JwtResponse();
        dto.setId(id);
        dto.setUsername(username);
        dto.setRoles(roles);
        dto.setAccessToken(accessToken);
        dto.setRefreshToken(refreshToken);
        return dto;
    }
}

