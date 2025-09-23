package ru.em.bcms.util.bankcard;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.With;
import ru.em.bcms.enam.Status;
import ru.em.bcms.model.dto.bankcard.BankCardUpdateDto;
import ru.em.bcms.util.TestBuilder;

import java.math.BigDecimal;

@With
@AllArgsConstructor
@NoArgsConstructor(staticName = "aBankCardUpdate")
public class BankCardUpdateTestBuilder implements TestBuilder<BankCardUpdateDto> {

    private Status status = Status.ACTIVE;
    private BigDecimal balance = BigDecimal.valueOf(2000);

    @Override
    public BankCardUpdateDto build() {
        BankCardUpdateDto dto = new BankCardUpdateDto();
        dto.setStatus(status);
        dto.setBalance(balance);
        return dto;
    }
}


