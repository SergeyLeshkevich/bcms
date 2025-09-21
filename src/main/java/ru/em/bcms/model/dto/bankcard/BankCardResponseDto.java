package ru.em.bcms.model.dto.bankcard;

import lombok.Data;
import ru.em.bcms.enam.Status;

import java.math.BigDecimal;

@Data
public class BankCardResponseDto {

    private String maskedNumber;

    private Status status;

    private BigDecimal balance;

    private String userName;
}

