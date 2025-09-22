package ru.em.bcms.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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
@RequiredArgsConstructor
public class BaseBankCardService implements BankCardService {

    private final BankCardRepository bankCardRepository;
    private final UserRepository userRepository;
    private final BankCardMapper bankCardMapper;

    @Override
    public BankCardResponseDto getById(Long id) {
        return bankCardMapper.toDto(bankCardRepository.findById(id)
                .orElseThrow(() -> EntityNotFoundException.of(BankCard.class, id)));
    }

    @Override
    @Transactional
    public BankCardResponseDto create(BankCardRequestDto dto) {
        BankCard bankCard = bankCardMapper.toEntity(dto, userRepository);
        BankCard saved = bankCardRepository.save(bankCard);
        return bankCardMapper.toDto(saved);
    }

    @Override
    @Transactional
    public BankCardResponseDto updateFields(Long id, BankCardUpdateDto dto) {
        BankCard bankCard = bankCardRepository.findById(id)
                .orElseThrow(() -> EntityNotFoundException.of(BankCard.class, id));
        bankCardMapper.updateFields(bankCard, dto);
        BankCard updated = bankCardRepository.save(bankCard);
        return bankCardMapper.toDto(updated);
    }

    @Override
    public void activate(Long id) {
        BankCard card = getCard(id);
        card.setStatus(Status.ACTIVE);
        bankCardRepository.save(card);
    }

    @Override
    public void block(Long id) {
        BankCard card = getCard(id);
        card.setStatus(Status.BLOCKED);
        bankCardRepository.save(card);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!bankCardRepository.existsById(id)) {
            throw EntityNotFoundException.of(BankCard.class, id);
        }
        bankCardRepository.deleteById(id);
    }

    @Override
    public Page<BankCardResponseDto> getAll(Pageable pageable) {
        return bankCardRepository.findAll(pageable)
                .map(bankCardMapper::toDto);
    }

    @Override
    public Page<BankCardResponseDto> getOwnCards(Long userId, Pageable pageable, String searchNumber) {
        Page<BankCard> bankCards;
        if (searchNumber != null && !searchNumber.isEmpty()) {
            searchNumber = CardEncryptionUtil.encrypt(searchNumber);
            bankCards = bankCardRepository.searchCards(userId, searchNumber, pageable);
        } else {
            bankCards = bankCardRepository.userCards(userId, pageable);
        }
        return bankCards
                .map(bankCardMapper::toDto);
    }

    @Override
    public void requestBlock(Long userId, BankCardBlockRequestDto dto) {
        BankCard card = getCard(dto.getCardId());
        if (!card.getUser().getId().equals(userId)) {
            throw new ProhibitedAccessException("Cannot block another user's card");
        }
        card.setStatus(Status.BLOCKED);
        bankCardRepository.save(card);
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
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BankCardResponseDto> filterCards(BankCardFilterDto filter, Pageable pageable) {
        Page<BankCard> cards = bankCardRepository.findByFilter(filter, pageable);
        return cards.map(bankCardMapper::toDto);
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

