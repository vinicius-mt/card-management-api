package com.cardmanager.api.repository;

import com.cardmanager.api.model.entity.Card;
import com.cardmanager.api.model.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CardRepository extends JpaRepository<Card, Long> {
    Optional<Card> findByCardNumberLast4AndClient(String last4Numbers, Client client);

    boolean existsByBatchNumber(String batchNumber);
}