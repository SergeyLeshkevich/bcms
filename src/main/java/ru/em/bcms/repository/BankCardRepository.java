package ru.em.bcms.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.em.bcms.model.entity.BankCard;

public interface BankCardRepository extends JpaRepository<BankCard, Long>, BankCardRepositoryCustom {
    @Query("""
                SELECT bc FROM BankCard bc
                WHERE bc.user.id = :userId
                  AND LOWER(bc.number) LIKE LOWER(CONCAT('%', :number, '%'))
            """)
    Page<BankCard> searchCards(@Param("userId") Long userId,
                               @Param("number") String number,
                               Pageable pageable);

    @Query("""
                SELECT bc FROM BankCard bc
                WHERE bc.user.id = :userId
            """)
    Page<BankCard> userCards(@Param("userId") Long userId,
                               Pageable pageable);

}

