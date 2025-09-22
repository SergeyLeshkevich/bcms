package ru.em.bcms.config;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

@Component
@ConfigurationProperties(prefix = "security.card")
@Data
@Validated
public class CardEncryptionProperties {

    @NotBlank
    private String secret;
}
