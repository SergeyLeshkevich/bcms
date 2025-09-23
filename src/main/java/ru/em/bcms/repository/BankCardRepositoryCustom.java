package ru.em.bcms.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ru.em.bcms.model.dto.bankcard.BankCardFilterDto;
import ru.em.bcms.model.entity.BankCard;

public interface BankCardRepositoryCustom {
    Page<BankCard> findByFilter(BankCardFilterDto filter, Pageable pageable);
}

