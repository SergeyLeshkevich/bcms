package ru.em.bcms.service;

import jakarta.servlet.http.HttpServletRequest;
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

    BankCardResponseDto getById(HttpServletRequest request, Long cardId);
    Page<BankCardResponseDto> getOwnCards(HttpServletRequest request, Pageable pageable, String searchNumber);
    void requestBlock(HttpServletRequest request, BankCardBlockRequestDto dto);
    void transferBetweenOwnCards(HttpServletRequest request, BankCardTransferRequestDto dto);
    BigDecimal getBalance(HttpServletRequest request, Long cardId);
    Page<BankCardResponseDto> filterCards(HttpServletRequest request, BankCardFilterDto filter, Pageable pageable);


    BankCardResponseDto create(BankCardRequestDto dto);
    BankCardResponseDto updateFields(Long id, BankCardUpdateDto dto);
    void activate(Long id);
    void block(Long id);
    void delete(Long id);
    Page<BankCardResponseDto> getAll(Pageable pageable);
}



