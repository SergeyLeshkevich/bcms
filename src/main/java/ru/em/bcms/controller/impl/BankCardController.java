package ru.em.bcms.controller.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
    public ResponseEntity<BankCardResponseDto> create(BankCardRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bankCardService.create(dto));
    }

    @Override
    public ResponseEntity<BankCardResponseDto> updateFields(Long id, BankCardUpdateDto dto) {
        return ResponseEntity.ok(bankCardService.updateFields(id, dto));
    }

    @Override
    public ResponseEntity<BankCardResponseDto> getById(Long id) {
        return ResponseEntity.ok(bankCardService.getById(id));
    }

    @Override
    public ResponseEntity<Page<BankCardResponseDto>> getAll(int page, int size, String sortBy) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));
        return ResponseEntity.ok(bankCardService.getAll(pageable));
    }

    @Override
    public ResponseEntity<Void> delete(Long id) {
        bankCardService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<Void> activate(Long id) {
        bankCardService.activate(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<Void> block(Long id) {
        bankCardService.block(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<Page<BankCardResponseDto>> getOwnCards(Long userId, String search, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<BankCardResponseDto> cards = bankCardService.getOwnCards(userId, pageable, search);
        return ResponseEntity.ok(cards);
    }

    @Override
    public ResponseEntity<Void> requestBlock(Long userId, BankCardBlockRequestDto dto) {
        bankCardService.requestBlock(userId, dto);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<Void> transfer(Long userId, BankCardTransferRequestDto dto) {
        bankCardService.transferBetweenOwnCards(userId, dto);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<BigDecimal> getBalance(Long id, Long userId) {
        BigDecimal balance = bankCardService.getBalance(id, userId);
        return ResponseEntity.ok(balance);
    }

    @Override
    public ResponseEntity<Page<BankCardResponseDto>> filterCards(BankCardFilterDto filter, int page, int size, String sortBy) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));
        Page<BankCardResponseDto> result = bankCardService.filterCards(filter, pageable);
        return ResponseEntity.ok(result);
    }

}

