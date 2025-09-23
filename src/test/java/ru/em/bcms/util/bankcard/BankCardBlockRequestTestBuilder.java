package ru.em.bcms.util.bankcard;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.With;
import ru.em.bcms.model.dto.bankcard.BankCardBlockRequestDto;
import ru.em.bcms.util.TestBuilder;

@With
@AllArgsConstructor
@NoArgsConstructor(staticName = "aBlockRequest")
public class BankCardBlockRequestTestBuilder implements TestBuilder<BankCardBlockRequestDto> {

    private Long cardId = 1L;
    private String reason = "Suspicious activity";

    @Override
    public BankCardBlockRequestDto build() {
        BankCardBlockRequestDto dto = new BankCardBlockRequestDto();
        dto.setCardId(cardId);
        dto.setReason(reason);
        return dto;
    }
}


