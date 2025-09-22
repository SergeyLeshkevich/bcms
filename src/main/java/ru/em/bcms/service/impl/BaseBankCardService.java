package ru.em.bcms.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import ru.em.bcms.enam.Status;
import ru.em.bcms.exception.EntityNotFoundException;
import ru.em.bcms.exception.ProhibitedAccessException;
import ru.em.bcms.mapper.BankCardMapper;
import ru.em.bcms.model.dto.bankcard.BankCardBlockRequestDto;
import ru.em.bcms.model.dto.bankcard.BankCardFilterDto;
import ru.em.bcms.model.dto.bankcard.BankCardRequestDto;
import ru.em.bcms.model.dto.bankcard.BankCardResponseDto;
import ru.em.bcms.model.dto.bankcard.BankCardTransferRequestDto;
import ru.em.bcms.model.dto.bankcard.BankCardUpdateDto;
import ru.em.bcms.model.entity.BankCard;
import ru.em.bcms.repository.BankCardRepository;
import ru.em.bcms.repository.UserRepository;
import ru.em.bcms.service.BankCardService;
import ru.em.bcms.util.CardEncryptionUtil;

import java.math.BigDecimal;

@Service
@Slf4j
@RequiredArgsConstructor
public class BaseBankCardService implements BankCardService {

    private final BankCardRepository bankCardRepository;
    private final UserRepository userRepository;
    private final BankCardMapper bankCardMapper;
    private final CardEncryptionUtil cardEncryptionUtil;

    @Override
    public BankCardResponseDto getById(Long id) {
        return bankCardMapper.toDto(getCard(id), cardEncryptionUtil);
    }

    @Override
    @Transactional
    public BankCardResponseDto create(BankCardRequestDto dto) {
        BankCard bankCard = bankCardMapper.toEntity(dto, userRepository, cardEncryptionUtil);
        BankCard saved = bankCardRepository.save(bankCard);
        log.info("Created bank card for userId={}, cardId={}", saved.getUser().getId(), saved.getId());
        return bankCardMapper.toDto(saved, cardEncryptionUtil);
    }

    @Override
    @Transactional
    public BankCardResponseDto updateFields(Long id, BankCardUpdateDto dto) {
        BankCard bankCard = getCard(id);
        bankCardMapper.updateFields(bankCard, dto);
        BankCard updated = bankCardRepository.save(bankCard);
        log.info("Updated bank card fields for cardId={}", id);
        return bankCardMapper.toDto(updated, cardEncryptionUtil);
    }

    @Override
    public void activate(Long id) {
        changeStatus(id, Status.ACTIVE);
    }

    @Override
    public void block(Long id) {
        changeStatus(id, Status.BLOCKED);
    }

    private void changeStatus(Long id, Status status) {
        BankCard card = getCard(id);
        card.setStatus(status);
        bankCardRepository.save(card);
        log.info("Changed status of cardId={} to {}", id, status);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!bankCardRepository.existsById(id)) {
            throw EntityNotFoundException.of(BankCard.class, id);
        }
        bankCardRepository.deleteById(id);
        log.info("Deleted bank card with id={}", id);
    }

    @Override
    public Page<BankCardResponseDto> getAll(Pageable pageable) {
        return bankCardRepository.findAll(pageable)
                .map(card -> bankCardMapper.toDto(card, cardEncryptionUtil));
    }

    @Override
    public Page<BankCardResponseDto> getOwnCards(Long userId, Pageable pageable, String searchNumber) {
        Page<BankCard> bankCards;
        if (StringUtils.hasText(searchNumber)) {
            String encrypted = cardEncryptionUtil.encrypt(searchNumber.trim());
            bankCards = bankCardRepository.searchCards(userId, encrypted, pageable);
        } else {
            bankCards = bankCardRepository.userCards(userId, pageable);
        }
        return bankCards.map(card -> bankCardMapper.toDto(card, cardEncryptionUtil));
    }

    @Override
    public void requestBlock(Long userId, BankCardBlockRequestDto dto) {
        BankCard card = getCard(dto.getCardId());
        if (!card.getUser().getId().equals(userId)) {
            throw new ProhibitedAccessException("Cannot block another user's card");
        }
        card.setStatus(Status.BLOCKED);
        bankCardRepository.save(card);
        log.info("User {} requested block for cardId={}", userId, dto.getCardId());
    }

    @Override
    @Transactional
    public void transferBetweenOwnCards(Long userId, BankCardTransferRequestDto dto) {
        BankCard from = getCard(dto.getFromCardId());
        BankCard to = getCard(dto.getToCardId());

        validateTransfer(userId, from, to, dto.getAmount());

        from.setBalance(from.getBalance().subtract(dto.getAmount()));
        to.setBalance(to.getBalance().add(dto.getAmount()));

        bankCardRepository.save(from);
        bankCardRepository.save(to);
        log.info("Transferred {} from card {} to card {} by user {}", dto.getAmount(), from.getId(), to.getId(), userId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BankCardResponseDto> filterCards(BankCardFilterDto filter, Pageable pageable) {
        return bankCardRepository.findByFilter(filter, pageable)
                .map(card -> bankCardMapper.toDto(card, cardEncryptionUtil));
    }

    @Override
    public BigDecimal getBalance(Long cardId, Long userId) {
        BankCard card = getCard(cardId);
        if (!card.getUser().getId().equals(userId)) {
            throw new ProhibitedAccessException("Cannot view another user's balance");
        }
        return card.getBalance();
    }

    private void validateTransfer(Long userId, BankCard from, BankCard to, BigDecimal amount) {
        if (!from.getUser().getId().equals(userId) || !to.getUser().getId().equals(userId)) {
            throw new ProhibitedAccessException("Transfer allowed only between own cards");
        }
        if (from.getId().equals(to.getId())) {
            throw new IllegalArgumentException("Cannot transfer to the same card");
        }
        if (from.getStatus() != Status.ACTIVE || to.getStatus() != Status.ACTIVE) {
            throw new IllegalStateException("Both cards must be active");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transfer amount must be positive");
        }
        if (from.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient funds");
        }
    }

    private BankCard getCard(Long id) {
        return bankCardRepository.findById(id)
                .orElseThrow(() -> EntityNotFoundException.of(BankCard.class, id));
    }
}


