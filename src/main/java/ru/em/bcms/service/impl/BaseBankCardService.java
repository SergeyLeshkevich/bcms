package ru.em.bcms.service.impl;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import ru.em.bcms.enam.Status;
import ru.em.bcms.exception.AccessDeniedException;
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
import ru.em.bcms.service.UserInnerService;
import ru.em.bcms.util.CardEncryptionUtil;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class BaseBankCardService implements BankCardService {

    private final BankCardRepository bankCardRepository;
    private final UserRepository userRepository;
    private final BankCardMapper bankCardMapper;
    private final CardEncryptionUtil cardEncryptionUtil;
    private final UserInnerService userInnerService;

    @Override
    public BankCardResponseDto getById(HttpServletRequest request, Long cardId) {
        Long userId = userInnerService.getUserIdFromContext(request);
        checkBelonging(userId, cardId);
        log.info("Bank card accessed");
        return bankCardMapper.toDto(getCard(cardId), cardEncryptionUtil);
    }

    @Override
    public Page<BankCardResponseDto> getOwnCards(HttpServletRequest request, Pageable pageable, String searchNumber) {
        Long userId = userInnerService.getUserIdFromContext(request);
        Page<BankCard> bankCards = StringUtils.hasText(searchNumber)
                ? bankCardRepository.searchCards(userId, cardEncryptionUtil.encrypt(searchNumber.trim()), pageable)
                : bankCardRepository.userCards(userId, pageable);
        log.info("Own cards retrieved");
        return bankCards.map(card -> bankCardMapper.toDto(card, cardEncryptionUtil));
    }

    @Override
    public void requestBlock(HttpServletRequest request, BankCardBlockRequestDto dto) {
        Long userId = userInnerService.getUserIdFromContext(request);
        BankCard card = getCard(dto.getCardId());
        if (!card.getUser().getId().equals(userId)) {
            throw new ProhibitedAccessException("Cannot block another user's card");
        }
        card.setStatus(Status.BLOCKED);
        bankCardRepository.save(card);
        log.info("Block request processed");
    }

    @Override
    public void transferBetweenOwnCards(HttpServletRequest request, BankCardTransferRequestDto dto) {
        Long userId = userInnerService.getUserIdFromContext(request);
        BankCard from = getCard(dto.getFromCardId());
        BankCard to = getCard(dto.getToCardId());
        validateTransfer(userId, from, to, dto.getAmount());
        from.setBalance(from.getBalance().subtract(dto.getAmount()));
        to.setBalance(to.getBalance().add(dto.getAmount()));
        bankCardRepository.save(from);
        bankCardRepository.save(to);
        log.info("Transfer completed");
    }

    @Override
    public BigDecimal getBalance(HttpServletRequest request, Long cardId) {
        Long userId = userInnerService.getUserIdFromContext(request);
        BankCard card = getCard(cardId);
        if (!card.getUser().getId().equals(userId)) {
            throw new ProhibitedAccessException("Cannot view another user's balance");
        }
        log.info("Balance retrieved");
        return card.getBalance();
    }

    @Override
    public Page<BankCardResponseDto> filterCards(HttpServletRequest request, BankCardFilterDto filter, Pageable pageable) {
        Long userId = userInnerService.getUserIdFromContext(request);
        filter.setUserId(userId);
        log.info("Card filter applied");
        return bankCardRepository.findByFilter(filter, pageable)
                .map(card -> bankCardMapper.toDto(card, cardEncryptionUtil));
    }

    @Override
    public BankCardResponseDto create(BankCardRequestDto dto) {
        BankCard bankCard = bankCardMapper.toEntity(dto, userRepository, cardEncryptionUtil);
        BankCard saved = bankCardRepository.save(bankCard);
        log.info("Bank card created");
        return bankCardMapper.toDto(saved, cardEncryptionUtil);
    }

    @Override
    public BankCardResponseDto updateFields(Long id, BankCardUpdateDto dto) {
        BankCard bankCard = getCard(id);
        bankCard = bankCardMapper.updateFields(bankCard, dto);
        BankCard updated = bankCardRepository.save(bankCard);
        log.info("Bank card updated");
        return bankCardMapper.toDto(updated, cardEncryptionUtil);
    }

    @Override
    public void activate(Long id) {
        changeStatus(id, Status.ACTIVE);
        log.info("Bank card activated");
    }

    @Override
    public void block(Long id) {
        changeStatus(id, Status.BLOCKED);
        log.info("Bank card blocked");
    }

    @Override
    public void delete(Long id) {
        if (!bankCardRepository.existsById(id)) {
            throw EntityNotFoundException.of(BankCard.class, id);
        }
        bankCardRepository.deleteById(id);
        log.info("Bank card deleted");
    }

    @Override
    public Page<BankCardResponseDto> getAll(Pageable pageable) {
        log.info("All bank cards retrieved");
        return bankCardRepository.findAll(pageable)
                .map(card -> bankCardMapper.toDto(card, cardEncryptionUtil));
    }

    private void changeStatus(Long id, Status status) {
        BankCard card = getCard(id);
        card.setStatus(status);
        bankCardRepository.save(card);
    }

    private BankCard getCard(Long id) {
        return bankCardRepository.findById(id)
                .orElseThrow(() -> EntityNotFoundException.of(BankCard.class, id));
    }

    private void checkBelonging(Long userId, Long cardId) {
        BankCard card = getCard(cardId);
        if (!userId.equals(card.getUser().getId())) {
            throw new AccessDeniedException("Access to a bank card is closed");
        }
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
}




