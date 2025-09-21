package ru.em.bcms.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ru.em.bcms.model.dto.bankcard.BankCardBlockRequestDto;
import ru.em.bcms.model.dto.bankcard.BankCardFilterDto;
import ru.em.bcms.model.dto.bankcard.BankCardRequestDto;
import ru.em.bcms.model.dto.bankcard.BankCardResponseDto;
import ru.em.bcms.model.dto.bankcard.BankCardTransferRequestDto;
import ru.em.bcms.model.dto.bankcard.BankCardUpdateDto;

import java.math.BigDecimal;

public interface BankCardService {

    BankCardResponseDto getById(Long id);
    BankCardResponseDto create(BankCardRequestDto dto);
    BankCardResponseDto updateFields(Long id, BankCardUpdateDto dto);
    void activate(Long id);
    void block(Long id);
    void delete(Long id);
    Page<BankCardResponseDto> getAll(Pageable pageable);
    Page<BankCardResponseDto> filterCards(BankCardFilterDto filter, Pageable pageable);


    Page<BankCardResponseDto> getOwnCards(Long userId, Pageable pageable, String search);
    void requestBlock(Long userId, BankCardBlockRequestDto dto);
    void transferBetweenOwnCards(Long userId, BankCardTransferRequestDto dto);
    BigDecimal getBalance(Long cardId, Long userId);
}


