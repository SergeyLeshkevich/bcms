package ru.em.bcms.util.bankcard;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.With;
import ru.em.bcms.enam.Status;
import ru.em.bcms.model.dto.bankcard.BankCardRequestDto;
import ru.em.bcms.util.TestBuilder;

import java.math.BigDecimal;

@With
@AllArgsConstructor
@NoArgsConstructor(staticName = "aBankCardRequest")
public class BankCardRequestTestBuilder implements TestBuilder<BankCardRequestDto> {

    private String number = "1234567890123456";
    private Long userId = 1L;
    private Status status = Status.ACTIVE;
    private BigDecimal balance = BigDecimal.valueOf(1000);

    @Override
    public BankCardRequestDto build() {
        BankCardRequestDto dto = new BankCardRequestDto();
        dto.setNumber(number);
        dto.setUserId(userId);
        dto.setStatus(status);
        dto.setBalance(balance);
        return dto;
    }
}


