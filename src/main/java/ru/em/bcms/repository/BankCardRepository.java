package ru.em.bcms.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.em.bcms.model.entity.BankCard;

public interface BankCardRepository extends JpaRepository<BankCard, Long> {
}
