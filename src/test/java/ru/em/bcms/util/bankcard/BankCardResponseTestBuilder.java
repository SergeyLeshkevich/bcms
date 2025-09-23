package ru.em.bcms.util.bankcard;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.With;
import ru.em.bcms.enam.Status;
import ru.em.bcms.model.dto.bankcard.BankCardResponseDto;
import ru.em.bcms.util.TestBuilder;

import java.math.BigDecimal;

@With
@AllArgsConstructor
@NoArgsConstructor(staticName = "aBankCardResponse")
public class BankCardResponseTestBuilder implements TestBuilder<BankCardResponseDto> {

    private String maskedNumber = "**** **** **** 3456";
    private Status status = Status.ACTIVE;
    private BigDecimal balance = BigDecimal.valueOf(1000);
    private String userName = "John Doe";

    @Override
    public BankCardResponseDto build() {
        BankCardResponseDto dto = new BankCardResponseDto();
        dto.setMaskedNumber(maskedNumber);
        dto.setStatus(status);
        dto.setBalance(balance);
        dto.setUserName(userName);
        return dto;
    }
}


