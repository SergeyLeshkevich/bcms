package ru.em.bcms.model.dto.bankcard;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import ru.em.bcms.enam.Status;

import java.math.BigDecimal;

@Data
public class BankCardRequestDto {
    @NotBlank
    private String number;

    @NotNull
    private Long userId;

    @NotNull
    private Status status;

    @NotNull
    private BigDecimal balance;
}

