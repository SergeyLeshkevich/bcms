package ru.em.bcms.util.bankcard;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.With;
import ru.em.bcms.enam.Status;
import ru.em.bcms.model.dto.bankcard.BankCardFilterDto;
import ru.em.bcms.util.TestBuilder;

import java.math.BigDecimal;

@With
@AllArgsConstructor
@NoArgsConstructor(staticName = "aBankCardFilter")
public class BankCardFilterTestBuilder implements TestBuilder<BankCardFilterDto> {

    private Status status = Status.ACTIVE;
    private Long userId = 1L;
    private BigDecimal minBalance = BigDecimal.valueOf(100);
    private BigDecimal maxBalance = BigDecimal.valueOf(1000);

    @Override
    public BankCardFilterDto build() {
        BankCardFilterDto dto = new BankCardFilterDto();
        dto.setStatus(status);
        dto.setUserId(userId);
        dto.setMinBalance(minBalance);
        dto.setMaxBalance(maxBalance);
        return dto;
    }
}


