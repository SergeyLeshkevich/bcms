package ru.em.bcms.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.query.QueryUtils;
import org.springframework.stereotype.Repository;
import ru.em.bcms.model.dto.bankcard.BankCardFilterDto;
import ru.em.bcms.model.entity.BankCard;

import java.util.ArrayList;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class BankCardRepositoryImpl implements BankCardRepositoryCustom {

    private final EntityManager entityManager;

    @Override
    public Page<BankCard> findByFilter(BankCardFilterDto filter, Pageable pageable) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();

        CriteriaQuery<BankCard> query = cb.createQuery(BankCard.class);
        Root<BankCard> root = query.from(BankCard.class);
        root.fetch("user", JoinType.LEFT);

        Predicate[] predicates = buildPredicates(filter, cb, root);
        query.where(cb.and(predicates));
        query.orderBy(QueryUtils.toOrders(pageable.getSort(), root, cb));

        List<BankCard> resultList = fetchPage(query, pageable);
        long total = countTotal(predicates, cb);

        return new PageImpl<>(resultList, pageable, total);
    }

    private Predicate[] buildPredicates(BankCardFilterDto filter, CriteriaBuilder cb, Root<BankCard> root) {
        List<Predicate> predicates = new ArrayList<>();

        if (filter.getStatus() != null) {
            predicates.add(cb.equal(root.get("status"), filter.getStatus()));
        }

        if (filter.getUserId() != null) {
            predicates.add(cb.equal(root.get("user").get("id"), filter.getUserId()));
        }

        if (filter.getMinBalance() != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("balance"), filter.getMinBalance()));
        }

        if (filter.getMaxBalance() != null) {
            predicates.add(cb.lessThanOrEqualTo(root.get("balance"), filter.getMaxBalance()));
        }

        return predicates.toArray(new Predicate[0]);
    }

    private List<BankCard> fetchPage(CriteriaQuery<BankCard> query, Pageable pageable) {
        TypedQuery<BankCard> typedQuery = entityManager.createQuery(query);
        typedQuery.setFirstResult(Math.max(0, (int) pageable.getOffset())); // защита от отрицательного offset
        typedQuery.setMaxResults(pageable.getPageSize());
        return typedQuery.getResultList();
    }

    private long countTotal(Predicate[] predicates, CriteriaBuilder cb) {
        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<BankCard> countRoot = countQuery.from(BankCard.class);
        countQuery.select(cb.count(countRoot)).where(cb.and(predicates));
        return entityManager.createQuery(countQuery).getSingleResult();
    }
}



