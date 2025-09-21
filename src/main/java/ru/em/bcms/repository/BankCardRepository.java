package ru.em.bcms.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.em.bcms.model.entity.BankCard;

public interface BankCardRepository extends JpaRepository<BankCard, Long>, BankCardRepositoryCustom {
    Page<BankCard> findByUserIdAndNumberContainingIgnoreCase(Long userId, String number, Pageable pageable);
}

