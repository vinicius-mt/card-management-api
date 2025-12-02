package com.cardmanager.api.repository;

import com.cardmanager.api.model.entity.ApiLog;
import com.cardmanager.api.model.entity.Client;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;

public interface ApiLogRepository extends JpaRepository<ApiLog, Long> {

    Page<ApiLog> findByCreatedAtBetween(Instant start, Instant end, Pageable pageable);

    Page<ApiLog> findByClientAndCreatedAtBetween(Client client, Instant start, Instant end, Pageable pageable);
}
