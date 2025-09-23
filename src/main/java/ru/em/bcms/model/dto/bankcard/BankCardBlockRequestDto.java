package ru.em.bcms.model.dto.bankcard;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BankCardBlockRequestDto {
    @NotNull
    private Long cardId;

    @NotBlank
    private String reason;
}

