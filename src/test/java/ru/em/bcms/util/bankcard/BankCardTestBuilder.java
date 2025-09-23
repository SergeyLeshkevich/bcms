package ru.em.bcms.util.bankcard;


import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.With;
import ru.em.bcms.enam.Status;
import ru.em.bcms.model.entity.BankCard;
import ru.em.bcms.model.entity.user.User;
import ru.em.bcms.util.TestBuilder;
import ru.em.bcms.util.user.UserTestBuilder;

import java.math.BigDecimal;

@With
@AllArgsConstructor
@NoArgsConstructor(staticName = "aBankCard")
public class BankCardTestBuilder implements TestBuilder<BankCard> {

    private Long id = 1L;
    private String number = "1234567890123456";
    private BigDecimal balance = BigDecimal.valueOf(1000);
    private Status status = Status.ACTIVE;
    private User user = UserTestBuilder.aUser().build();

    @Override
    public BankCard build() {
        return new BankCard(id, number, user, status, balance);
    }
}

