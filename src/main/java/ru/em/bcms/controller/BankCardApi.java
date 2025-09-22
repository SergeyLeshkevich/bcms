package ru.em.bcms.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ru.em.bcms.model.dto.bankcard.BankCardBlockRequestDto;
import ru.em.bcms.model.dto.bankcard.BankCardFilterDto;
import ru.em.bcms.model.dto.bankcard.BankCardRequestDto;
import ru.em.bcms.model.dto.bankcard.BankCardResponseDto;
import ru.em.bcms.model.dto.bankcard.BankCardTransferRequestDto;
import ru.em.bcms.model.dto.bankcard.BankCardUpdateDto;

import java.math.BigDecimal;

@Validated
@RequestMapping("/api/bank-cards")
public interface BankCardApi {

    @GetMapping("/own")
    Page<BankCardResponseDto> getOwnCards(HttpServletRequest request,
                                          Pageable pageable,
                                          @RequestParam(required = false) String search);

    @GetMapping("/{id}")
    BankCardResponseDto getById(HttpServletRequest request, @PathVariable Long id);

    @PatchMapping("/request-block")
    void requestBlock(HttpServletRequest request, @RequestBody BankCardBlockRequestDto dto);

    @PostMapping("/transfer")
    void transfer(HttpServletRequest request, @RequestBody BankCardTransferRequestDto dto);

    @GetMapping("/{id}/balance")
    BigDecimal getBalance(HttpServletRequest request, @PathVariable Long id);

    @PostMapping("/filter")
    Page<BankCardResponseDto> filter(HttpServletRequest request,
                                     @RequestBody BankCardFilterDto filter,
                                     Pageable pageable);

    @PostMapping
    BankCardResponseDto create(@RequestBody BankCardRequestDto dto);

    @PutMapping("/{id}")
    BankCardResponseDto update(@PathVariable Long id, @RequestBody BankCardUpdateDto dto);

    @PatchMapping("/{id}/activate")
    void activate(@PathVariable Long id);

    @PatchMapping("/{id}/block")
    void block(@PathVariable Long id);

    @DeleteMapping("/{id}")
    void delete(@PathVariable Long id);

    @GetMapping
    Page<BankCardResponseDto> getAll(Pageable pageable);
}



