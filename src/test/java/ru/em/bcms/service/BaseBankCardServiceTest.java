package ru.em.bcms.service;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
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
import ru.em.bcms.model.entity.user.User;
import ru.em.bcms.repository.BankCardRepository;
import ru.em.bcms.repository.UserRepository;
import ru.em.bcms.service.impl.BaseBankCardService;
import ru.em.bcms.util.bankcard.BankCardBlockRequestTestBuilder;
import ru.em.bcms.util.bankcard.BankCardFilterTestBuilder;
import ru.em.bcms.util.bankcard.BankCardRequestTestBuilder;
import ru.em.bcms.util.bankcard.BankCardResponseTestBuilder;
import ru.em.bcms.util.bankcard.BankCardTestBuilder;
import ru.em.bcms.util.bankcard.BankCardTransferRequestTestBuilder;
import ru.em.bcms.util.bankcard.BankCardUpdateTestBuilder;
import ru.em.bcms.util.CardEncryptionUtil;
import ru.em.bcms.util.user.UserTestBuilder;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
class BaseBankCardServiceTest {

    @Mock
    private BankCardRepository bankCardRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private BankCardMapper bankCardMapper;

    @Mock
    private CardEncryptionUtil cardEncryptionUtil;

    @Mock
    private UserInnerService userInnerService;

    @Mock
    private HttpServletRequest request;

    @InjectMocks private BaseBankCardService bankCardService;


    @Test
    void testGetByIdShouldReturnCardWhenUserOwnsIt() {
        Long userId = 1L;
        Long cardId = 10L;
        BankCard card = BankCardTestBuilder.aBankCard()
                .withId(cardId)
                .withUser(UserTestBuilder.aUser().withId(userId).withName("John Doe").build())
                .build();

        BankCardResponseDto response = BankCardResponseTestBuilder.aBankCardResponse()
                .withMaskedNumber("**** **** **** 3456")
                .withStatus(card.getStatus())
                .withBalance(card.getBalance())
                .withUserName("John Doe")
                .build();

        when(userInnerService.getUserIdFromContext(request)).thenReturn(userId);
        when(bankCardRepository.findById(cardId)).thenReturn(Optional.of(card));
        when(bankCardMapper.toDto(card, cardEncryptionUtil)).thenReturn(response);

        BankCardResponseDto result = bankCardService.getById(request, cardId);

        assertThat(result).isEqualTo(response);
        verify(bankCardRepository, times(2)).findById(cardId);
        verify(bankCardMapper).toDto(card, cardEncryptionUtil);

    }

    @Test
    void testGetByIdShouldThrowAccessDeniedWhenUserMismatch() {
        Long userId = 1L;
        BankCard card = BankCardTestBuilder.aBankCard().withUser(UserTestBuilder.aUser().withId(99L).build()).build();

        when(userInnerService.getUserIdFromContext(request)).thenReturn(userId);
        when(bankCardRepository.findById(card.getId())).thenReturn(Optional.of(card));

        assertThatThrownBy(() -> bankCardService.getById(request, card.getId()))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessage("Access to a bank card is closed");
    }

    @Test
    void testGetByIdShouldThrowEntityNotFound() {
        Long cardId = 1L;
        when(bankCardRepository.findById(cardId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bankCardService.getById(request, cardId))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("BankCard with 1 not found");
    }

    @Test
    void testGetOwnCardsShouldReturnUserCards() {
        Long userId = 1L;
        Pageable pageable = PageRequest.of(0, 10);
        BankCard card = BankCardTestBuilder.aBankCard().withUser(UserTestBuilder.aUser().withId(userId).build()).build();
        Page<BankCard> page = new PageImpl<>(List.of(card));
        BankCardResponseDto dto = BankCardResponseTestBuilder.aBankCardResponse().build();

        when(userInnerService.getUserIdFromContext(request)).thenReturn(userId);
        when(bankCardRepository.userCards(userId, pageable)).thenReturn(page);
        when(bankCardMapper.toDto(card, cardEncryptionUtil)).thenReturn(dto);

        Page<BankCardResponseDto> result = bankCardService.getOwnCards(request, pageable, null);

        assertThat(result.getContent()).containsExactly(dto);
    }

    @Test
    void testGetOwnCardsShouldSearchByEncryptedNumber() {
        Long userId = 1L;
        String search = "1234";
        String encrypted = "ENCRYPTED";
        Pageable pageable = PageRequest.of(0, 10);
        BankCard card = BankCardTestBuilder.aBankCard().build();
        Page<BankCard> page = new PageImpl<>(List.of(card));
        BankCardResponseDto dto = BankCardResponseTestBuilder.aBankCardResponse().build();

        when(userInnerService.getUserIdFromContext(request)).thenReturn(userId);
        when(cardEncryptionUtil.encrypt(search)).thenReturn(encrypted);
        when(bankCardRepository.searchCards(userId, encrypted, pageable)).thenReturn(page);
        when(bankCardMapper.toDto(card, cardEncryptionUtil)).thenReturn(dto);

        Page<BankCardResponseDto> result = bankCardService.getOwnCards(request, pageable, search);

        assertThat(result.getContent()).containsExactly(dto);
    }

    @Test
    void testRequestBlockShouldBlockCardWhenUserOwnsIt() {
        Long userId = 1L;
        BankCard card = BankCardTestBuilder.aBankCard().withUser(UserTestBuilder.aUser().withId(userId).build()).build();
        BankCardBlockRequestDto dto = BankCardBlockRequestTestBuilder.aBlockRequest().withCardId(card.getId()).build();

        when(userInnerService.getUserIdFromContext(request)).thenReturn(userId);
        when(bankCardRepository.findById(card.getId())).thenReturn(Optional.of(card));

        bankCardService.requestBlock(request, dto);

        assertThat(card.getStatus()).isEqualTo(Status.BLOCKED);
        verify(bankCardRepository).save(card);
    }

    @Test
    void testRequestBlockShouldThrowProhibitedAccess() {
        Long userId = 1L;
        BankCard card = BankCardTestBuilder.aBankCard().withUser(UserTestBuilder.aUser().withId(99L).build()).build();
        BankCardBlockRequestDto dto = BankCardBlockRequestTestBuilder.aBlockRequest().withCardId(card.getId()).build();

        when(userInnerService.getUserIdFromContext(request)).thenReturn(userId);
        when(bankCardRepository.findById(card.getId())).thenReturn(Optional.of(card));

        assertThatThrownBy(() -> bankCardService.requestBlock(request, dto))
                .isInstanceOf(ProhibitedAccessException.class)
                .hasMessage("Cannot block another user's card");
    }

    @Test
    void testCreateShouldMapAndPersistBankCard() {
        BankCardRequestDto requestDto = BankCardRequestTestBuilder.aBankCardRequest()
                .withNumber("1234567890123456")
                .withUserId(1L)
                .withStatus(Status.ACTIVE)
                .withBalance(BigDecimal.valueOf(1000))
                .build();

        BankCard mappedEntity = BankCardTestBuilder.aBankCard()
                .withNumber(requestDto.getNumber())
                .withStatus(requestDto.getStatus())
                .withBalance(requestDto.getBalance())
                .build();

        BankCard savedEntity = BankCardTestBuilder.aBankCard()
                .withId(99L)
                .withNumber(requestDto.getNumber())
                .withStatus(requestDto.getStatus())
                .withBalance(requestDto.getBalance())
                .build();

        BankCardResponseDto responseDto = BankCardResponseTestBuilder.aBankCardResponse()
                .withMaskedNumber("**** **** **** 3456")
                .withStatus(savedEntity.getStatus())
                .withBalance(savedEntity.getBalance())
                .withUserName("John Doe")
                .build();

        when(bankCardMapper.toEntity(requestDto, userRepository, cardEncryptionUtil)).thenReturn(mappedEntity);
        when(bankCardRepository.save(mappedEntity)).thenReturn(savedEntity);
        when(bankCardMapper.toDto(savedEntity, cardEncryptionUtil)).thenReturn(responseDto);

        BankCardResponseDto result = bankCardService.create(requestDto);

        assertThat(result).isEqualTo(responseDto);
        verify(bankCardMapper).toEntity(requestDto, userRepository, cardEncryptionUtil);
        verify(bankCardRepository).save(mappedEntity);
        verify(bankCardMapper).toDto(savedEntity, cardEncryptionUtil);
    }


    @Test
    void testTransferShouldSucceedWhenValid() {
        Long userId = 1L;
        BankCard from = BankCardTestBuilder.aBankCard().withId(1L).withUser(UserTestBuilder.aUser().withId(userId).build()).withBalance(BigDecimal.valueOf(500)).build();
        BankCard to = BankCardTestBuilder.aBankCard().withId(2L).withUser(from.getUser()).withBalance(BigDecimal.valueOf(100)).build();
        BankCardTransferRequestDto dto = BankCardTransferRequestTestBuilder.aTransferRequest().withFromCardId(1L).withToCardId(2L).withAmount(BigDecimal.valueOf(200)).build();

        when(userInnerService.getUserIdFromContext(request)).thenReturn(userId);
        when(bankCardRepository.findById(1L)).thenReturn(Optional.of(from));
        when(bankCardRepository.findById(2L)).thenReturn(Optional.of(to));

        bankCardService.transferBetweenOwnCards(request, dto);

        assertThat(from.getBalance()).isEqualTo(BigDecimal.valueOf(300));
        assertThat(to.getBalance()).isEqualTo(BigDecimal.valueOf(300));
        verify(bankCardRepository).save(from);
        verify(bankCardRepository).save(to);
    }

    @Test
    void testTransferShouldThrowProhibitedAccessWhenCardsNotOwned() {
        Long userId = 1L;
        BankCard from = BankCardTestBuilder.aBankCard().withId(1L).withUser(UserTestBuilder.aUser().withId(99L).build()).build();
        BankCard to = BankCardTestBuilder.aBankCard().withId(2L).withUser(UserTestBuilder.aUser().withId(99L).build()).build();
        BankCardTransferRequestDto dto = BankCardTransferRequestTestBuilder.aTransferRequest().withFromCardId(1L).withToCardId(2L).build();

        when(userInnerService.getUserIdFromContext(request)).thenReturn(userId);
        when(bankCardRepository.findById(1L)).thenReturn(Optional.of(from));
        when(bankCardRepository.findById(2L)).thenReturn(Optional.of(to));

        assertThatThrownBy(() -> bankCardService.transferBetweenOwnCards(request, dto))
                .isInstanceOf(ProhibitedAccessException.class)
                .hasMessage("Transfer allowed only between own cards");
    }

    @Test
    void testTransferShouldThrowIllegalArgumentWhenSameCard() {
        BankCard card = BankCardTestBuilder.aBankCard().withId(1L).build();
        BankCardTransferRequestDto dto = BankCardTransferRequestTestBuilder.aTransferRequest().withFromCardId(1L).withToCardId(1L).build();

        when(userInnerService.getUserIdFromContext(request)).thenReturn(card.getUser().getId());
        when(bankCardRepository.findById(1L)).thenReturn(Optional.of(card));

        assertThatThrownBy(() -> bankCardService.transferBetweenOwnCards(request, dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Cannot transfer to the same card");
    }

    @Test
    void testTransferShouldThrowIllegalStateWhenInactive() {
        Long userId = 1L;
        BankCard from = BankCardTestBuilder.aBankCard()
                .withId(1L)
                .withStatus(Status.BLOCKED)
                .withUser(UserTestBuilder.aUser().withId(userId).build())
                .build();
        BankCard to = BankCardTestBuilder.aBankCard()
                .withId(2L)
                .withStatus(Status.ACTIVE)
                .withUser(from.getUser())
                .build();
        BankCardTransferRequestDto dto = BankCardTransferRequestTestBuilder.aTransferRequest()
                .withFromCardId(1L)
                .withToCardId(2L)
                .withAmount(BigDecimal.valueOf(100))
                .build();

        when(userInnerService.getUserIdFromContext(request)).thenReturn(userId);
        when(bankCardRepository.findById(1L)).thenReturn(Optional.of(from));
        when(bankCardRepository.findById(2L)).thenReturn(Optional.of(to));

        assertThatThrownBy(() -> bankCardService.transferBetweenOwnCards(request, dto))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Both cards must be active");
    }

    @Test
    void testTransferShouldThrowIllegalArgumentWhenAmountIsZeroOrNegative() {
        Long userId = 1L;
        BankCard from = BankCardTestBuilder.aBankCard()
                .withId(1L)
                .withBalance(BigDecimal.valueOf(500))
                .withUser(UserTestBuilder.aUser().withId(userId).build())
                .build();
        BankCard to = BankCardTestBuilder.aBankCard()
                .withId(2L)
                .withUser(from.getUser())
                .build();
        BankCardTransferRequestDto dto = BankCardTransferRequestTestBuilder.aTransferRequest()
                .withFromCardId(1L)
                .withToCardId(2L)
                .withAmount(BigDecimal.ZERO)
                .build();

        when(userInnerService.getUserIdFromContext(request)).thenReturn(userId);
        when(bankCardRepository.findById(1L)).thenReturn(Optional.of(from));
        when(bankCardRepository.findById(2L)).thenReturn(Optional.of(to));

        assertThatThrownBy(() -> bankCardService.transferBetweenOwnCards(request, dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Transfer amount must be positive");
    }

    @Test
    void testTransferShouldThrowIllegalArgumentWhenInsufficientFunds() {
        Long userId = 1L;
        BankCard from = BankCardTestBuilder.aBankCard()
                .withId(1L)
                .withBalance(BigDecimal.valueOf(50))
                .withUser(UserTestBuilder.aUser().withId(userId).build())
                .build();
        BankCard to = BankCardTestBuilder.aBankCard()
                .withId(2L)
                .withUser(from.getUser())
                .build();
        BankCardTransferRequestDto dto = BankCardTransferRequestTestBuilder.aTransferRequest()
                .withFromCardId(1L)
                .withToCardId(2L)
                .withAmount(BigDecimal.valueOf(100))
                .build();

        when(userInnerService.getUserIdFromContext(request)).thenReturn(userId);
        when(bankCardRepository.findById(1L)).thenReturn(Optional.of(from));
        when(bankCardRepository.findById(2L)).thenReturn(Optional.of(to));

        assertThatThrownBy(() -> bankCardService.transferBetweenOwnCards(request, dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Insufficient funds");
    }

    @Test
    void testGetBalanceShouldReturnBalanceWhenUserOwnsCard() {
        Long userId = 1L;
        BankCard card = BankCardTestBuilder.aBankCard()
                .withBalance(BigDecimal.valueOf(777))
                .withUser(UserTestBuilder.aUser().withId(userId).build())
                .build();

        when(userInnerService.getUserIdFromContext(request)).thenReturn(userId);
        when(bankCardRepository.findById(card.getId())).thenReturn(Optional.of(card));

        BigDecimal result = bankCardService.getBalance(request, card.getId());

        assertThat(result).isEqualTo(BigDecimal.valueOf(777));
    }

    @Test
    void testGetBalanceShouldThrowProhibitedAccessWhenUserMismatch() {
        Long userId = 1L;
        BankCard card = BankCardTestBuilder.aBankCard()
                .withUser(UserTestBuilder.aUser().withId(99L).build())
                .build();

        when(userInnerService.getUserIdFromContext(request)).thenReturn(userId);
        when(bankCardRepository.findById(card.getId())).thenReturn(Optional.of(card));

        assertThatThrownBy(() -> bankCardService.getBalance(request, card.getId()))
                .isInstanceOf(ProhibitedAccessException.class)
                .hasMessage("Cannot view another user's balance");
    }

    @Test
    void testFilterCardsShouldApplyUserIdAndReturnMappedPage() {
        Long userId = 1L;
        Pageable pageable = PageRequest.of(0, 10);
        BankCardFilterDto filter = BankCardFilterTestBuilder.aBankCardFilter().build();
        filter.setUserId(userId); // корректное присваивание

        BankCard card = BankCardTestBuilder.aBankCard()
                .withUser(UserTestBuilder.aUser().withId(userId).withName("John Doe").build())
                .build();

        BankCardResponseDto dto = BankCardResponseTestBuilder.aBankCardResponse()
                .withMaskedNumber("**** **** **** 3456")
                .withStatus(card.getStatus())
                .withBalance(card.getBalance())
                .withUserName("John Doe")
                .build();

        Page<BankCard> page = new PageImpl<>(List.of(card));

        when(userInnerService.getUserIdFromContext(request)).thenReturn(userId);
        when(bankCardRepository.findByFilter(filter, pageable)).thenReturn(page);
        when(bankCardMapper.toDto(card, cardEncryptionUtil)).thenReturn(dto);

        Page<BankCardResponseDto> result = bankCardService.filterCards(request, filter, pageable);

        assertThat(result.getContent()).containsExactly(dto);
        verify(userInnerService).getUserIdFromContext(request);
        verify(bankCardRepository).findByFilter(filter, pageable);
        verify(bankCardMapper).toDto(card, cardEncryptionUtil);
    }


    @Test
    void testUpdateFieldsShouldUpdateAndReturnCard() {
        Long cardId = 1L;
        BankCardUpdateDto dto = BankCardUpdateTestBuilder.aBankCardUpdate()
                .withStatus(Status.BLOCKED)
                .withBalance(BigDecimal.valueOf(2000))
                .build();

        User user = UserTestBuilder.aUser().withId(1L).withName("John Doe").build();

        BankCard card = BankCardTestBuilder.aBankCard()
                .withId(cardId)
                .withUser(user)
                .withStatus(Status.ACTIVE)
                .withBalance(BigDecimal.valueOf(1000))
                .build();

        BankCard updated = BankCardTestBuilder.aBankCard()
                .withId(cardId)
                .withUser(user)
                .withStatus(dto.getStatus())
                .withBalance(dto.getBalance())
                .build();

        BankCardResponseDto response = BankCardResponseTestBuilder.aBankCardResponse()
                .withMaskedNumber("**** **** **** 3456")
                .withStatus(dto.getStatus())
                .withBalance(dto.getBalance())
                .withUserName("John Doe")
                .build();

        when(bankCardRepository.findById(cardId)).thenReturn(Optional.of(card));
        when(bankCardMapper.updateFields(card, dto)).thenReturn(updated);
        when(bankCardRepository.save(updated)).thenReturn(updated);
        when(bankCardMapper.toDto(updated, cardEncryptionUtil)).thenReturn(response);

        BankCardResponseDto result = bankCardService.updateFields(cardId, dto);

        assertThat(result).isEqualTo(response);
        verify(bankCardRepository).findById(cardId);
        verify(bankCardMapper).updateFields(card, dto);
        verify(bankCardRepository).save(updated);
        verify(bankCardMapper).toDto(updated, cardEncryptionUtil);
    }


    @Test
    void testUpdateFieldsShouldThrowEntityNotFound() {
        Long cardId = 1L;
        BankCardUpdateDto dto = BankCardUpdateTestBuilder.aBankCardUpdate().build();

        when(bankCardRepository.findById(cardId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bankCardService.updateFields(cardId, dto))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("BankCard with 1 not found");
    }

    @Test
    void testActivateShouldChangeStatusToActive() {
        Long cardId = 1L;
        BankCard card = BankCardTestBuilder.aBankCard().withStatus(Status.BLOCKED).build();

        when(bankCardRepository.findById(cardId)).thenReturn(Optional.of(card));

        bankCardService.activate(cardId);

        assertThat(card.getStatus()).isEqualTo(Status.ACTIVE);
        verify(bankCardRepository).save(card);
    }

    @Test
    void testBlockShouldChangeStatusToBlocked() {
        Long cardId = 1L;
        BankCard card = BankCardTestBuilder.aBankCard().withStatus(Status.ACTIVE).build();

        when(bankCardRepository.findById(cardId)).thenReturn(Optional.of(card));

        bankCardService.block(cardId);

        assertThat(card.getStatus()).isEqualTo(Status.BLOCKED);
        verify(bankCardRepository).save(card);
    }

    @Test
    void testDeleteShouldRemoveCardWhenExists() {
        Long cardId = 1L;
        when(bankCardRepository.existsById(cardId)).thenReturn(true);

        bankCardService.delete(cardId);

        verify(bankCardRepository).deleteById(cardId);
    }

    @Test
    void testDeleteShouldThrowEntityNotFoundWhenCardMissing() {
        Long cardId = 1L;
        when(bankCardRepository.existsById(cardId)).thenReturn(false);

        assertThatThrownBy(() -> bankCardService.delete(cardId))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("BankCard with 1 not found");

        verify(bankCardRepository, never()).deleteById(cardId);
    }

    @Test
    void testGetAllShouldReturnMappedPage() {
        Pageable pageable = PageRequest.of(0, 10);
        BankCard card = BankCardTestBuilder.aBankCard().build();
        BankCardResponseDto dto = BankCardResponseTestBuilder.aBankCardResponse().build();
        Page<BankCard> page = new PageImpl<>(List.of(card));

        when(bankCardRepository.findAll(pageable)).thenReturn(page);
        when(bankCardMapper.toDto(card, cardEncryptionUtil)).thenReturn(dto);

        Page<BankCardResponseDto> result = bankCardService.getAll(pageable);

        assertThat(result.getContent()).containsExactly(dto);
    }

}

