package com.example.payment.core.repository;

import com.example.payment.core.domain.Card;
import com.example.payment.core.domain.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import javax.persistence.LockModeType;
import java.util.Optional;

public interface CardRepository extends JpaRepository<Card, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Card c WHERE c.cardId = :cardId")
    Optional<Card> findByIdForUpdate(@Param("cardId") Long cardId);

}
