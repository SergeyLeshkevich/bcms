package ru.em.bcms.mapper;

import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import ru.em.bcms.exception.EntityNotFoundException;
import ru.em.bcms.model.dto.bankcard.BankCardRequestDto;
import ru.em.bcms.model.dto.bankcard.BankCardResponseDto;
import ru.em.bcms.model.dto.bankcard.BankCardUpdateDto;
import ru.em.bcms.model.entity.BankCard;
import ru.em.bcms.model.entity.user.User;
import ru.em.bcms.repository.UserRepository;
import ru.em.bcms.util.CardEncryptionUtil;

@Mapper(config = MappersConfig.class)
public interface BankCardMapper {

    @Mapping(target = "maskedNumber", expression = "java(maskCardNumber(cardEncryptionUtil.decrypt(bankCard.getNumber())))")
    @Mapping(target = "status", source = "status")
    @Mapping(target = "balance", source = "balance")
    @Mapping(target = "userName", expression = "java(bankCard.getUser().getName())")
    BankCardResponseDto toDto(BankCard bankCard, @Context CardEncryptionUtil cardEncryptionUtil);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "number", expression = "java(cardEncryptionUtil.encrypt(dto.getNumber()))")
    @Mapping(target = "user", expression = "java(resolveUser(dto.getUserId(), userRepository))")
    BankCard toEntity(BankCardRequestDto dto, @Context UserRepository userRepository,
                      @Context CardEncryptionUtil cardEncryptionUtil);

    BankCard updateFields(@MappingTarget BankCard bankCard, BankCardUpdateDto dto);

    default User resolveUser(Long userId, UserRepository userRepository) {
        return userRepository.findById(userId)
                .orElseThrow(() -> EntityNotFoundException.of(User.class, userId));
    }

    default String maskCardNumber(String number) {
        if (number == null || number.length() < 4) return "**** **** **** ****";
        String last4 = number.substring(number.length() - 4);
        return "**** **** **** " + last4;
    }
}

