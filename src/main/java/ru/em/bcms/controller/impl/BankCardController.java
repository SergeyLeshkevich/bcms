package ru.em.bcms.controller.impl;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.RestController;
import ru.em.bcms.controller.BankCardApi;
import ru.em.bcms.model.dto.bankcard.BankCardBlockRequestDto;
import ru.em.bcms.model.dto.bankcard.BankCardFilterDto;
import ru.em.bcms.model.dto.bankcard.BankCardRequestDto;
import ru.em.bcms.model.dto.bankcard.BankCardResponseDto;
import ru.em.bcms.model.dto.bankcard.BankCardTransferRequestDto;
import ru.em.bcms.model.dto.bankcard.BankCardUpdateDto;
import ru.em.bcms.service.BankCardService;

import java.math.BigDecimal;

@RestController
@RequiredArgsConstructor
public class BankCardController implements BankCardApi {

    private final BankCardService bankCardService;

    @Override
    public BankCardResponseDto getById(HttpServletRequest request, Long id) {
        return bankCardService.getById(request, id);
    }

    @Override
    public Page<BankCardResponseDto> getOwnCards(HttpServletRequest request, Pageable pageable, String search) {
        return bankCardService.getOwnCards(request, pageable, search);
    }

    @Override
    public void requestBlock(HttpServletRequest request, BankCardBlockRequestDto dto) {
        bankCardService.requestBlock(request, dto);
    }

    @Override
    public void transfer(HttpServletRequest request, BankCardTransferRequestDto dto) {
        bankCardService.transferBetweenOwnCards(request, dto);
    }

    @Override
    public BigDecimal getBalance(HttpServletRequest request, Long id) {
        return bankCardService.getBalance(request, id);
    }

    @Override
    public Page<BankCardResponseDto> filter(HttpServletRequest request, BankCardFilterDto filter, Pageable pageable) {
        return bankCardService.filterCards(request, filter, pageable);
    }

    @Override
    public BankCardResponseDto create(BankCardRequestDto dto) {
        return bankCardService.create(dto);
    }

    @Override
    public BankCardResponseDto update(Long id, BankCardUpdateDto dto) {
        return bankCardService.updateFields(id, dto);
    }

    @Override
    public void activate(Long id) {
        bankCardService.activate(id);
    }

    @Override
    public void block(Long id) {
        bankCardService.block(id);
    }

    @Override
    public void delete(Long id) {
        bankCardService.delete(id);
    }

    @Override
    public Page<BankCardResponseDto> getAll(Pageable pageable) {
        return bankCardService.getAll(pageable);
    }
}

