package ru.em.bcms.model.dto.bankcard;

import lombok.Data;
import ru.em.bcms.enam.Status;

import java.math.BigDecimal;

@Data
public class BankCardFilterDto {

    private Status status;

    private Long userId;

    private BigDecimal minBalance;

    private BigDecimal maxBalance;
}

