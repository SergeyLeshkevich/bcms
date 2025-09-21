package ru.em.bcms.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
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

@RequestMapping("/api/bank-cards")
public interface BankCardApi {

    @PostMapping
    ResponseEntity<BankCardResponseDto> create(@Valid @RequestBody BankCardRequestDto dto);

    @PatchMapping("/{id}")
    ResponseEntity<BankCardResponseDto> updateFields(@PathVariable Long id, @Valid @RequestBody BankCardUpdateDto dto);

    @GetMapping("/{id}")
    ResponseEntity<BankCardResponseDto> getById(@PathVariable Long id);

    @GetMapping
    ResponseEntity<Page<BankCardResponseDto>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy);

    @DeleteMapping("/{id}")
    ResponseEntity<Void> delete(@PathVariable Long id);

    @PatchMapping("/{id}/activate")
    ResponseEntity<Void> activate(@PathVariable Long id);

    @PatchMapping("/{id}/block")
    ResponseEntity<Void> block(@PathVariable Long id);

    @GetMapping("/own")
    ResponseEntity<Page<BankCardResponseDto>> getOwnCards(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size);

    @PostMapping("/request-block")
    ResponseEntity<Void> requestBlock(@RequestParam Long userId, @RequestBody BankCardBlockRequestDto dto);

    @PostMapping("/transfer")
    ResponseEntity<Void> transfer(@RequestParam Long userId, @RequestBody BankCardTransferRequestDto dto);

    @GetMapping("/{id}/balance")
    ResponseEntity<BigDecimal> getBalance(@PathVariable Long id, @RequestParam Long userId);

    @PostMapping("/admin/filter")
    ResponseEntity<Page<BankCardResponseDto>> filterCards(
            @RequestBody BankCardFilterDto filter,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy);


}

