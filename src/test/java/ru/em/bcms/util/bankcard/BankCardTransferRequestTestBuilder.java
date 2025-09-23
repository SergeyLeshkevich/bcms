package ru.em.bcms.util.bankcard;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.With;
import ru.em.bcms.model.dto.bankcard.BankCardTransferRequestDto;
import ru.em.bcms.util.TestBuilder;

import java.math.BigDecimal;

@With
@AllArgsConstructor
@NoArgsConstructor(staticName = "aTransferRequest")
public class BankCardTransferRequestTestBuilder implements TestBuilder<BankCardTransferRequestDto> {

    private Long fromCardId = 1L;
    private Long toCardId = 2L;
    private BigDecimal amount = BigDecimal.valueOf(100);

    @Override
    public BankCardTransferRequestDto build() {
        BankCardTransferRequestDto dto = new BankCardTransferRequestDto();
        dto.setFromCardId(fromCardId);
        dto.setToCardId(toCardId);
        dto.setAmount(amount);
        return dto;
    }
}


