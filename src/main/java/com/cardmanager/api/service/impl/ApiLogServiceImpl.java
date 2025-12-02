package com.cardmanager.api.service.impl;

import com.cardmanager.api.controller.response.ApiLogResponse;
import com.cardmanager.api.model.entity.ApiLog;
import com.cardmanager.api.model.entity.Client;
import com.cardmanager.api.repository.ApiLogRepository;
import com.cardmanager.api.repository.ClientRepository;
import com.cardmanager.api.service.IApiLogService;
import io.micrometer.common.util.StringUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

@Slf4j
@Service
@RequiredArgsConstructor
public class ApiLogServiceImpl implements IApiLogService {

    private final ApiLogRepository apiLogRepository;
    private final ClientRepository clientRepository;

    @Override
    public Page<ApiLogResponse> getLogs(String clientUsername, LocalDate date, Pageable pageable) {
        Instant startOfDay = date.atStartOfDay(ZoneId.systemDefault()).toInstant();
        Instant endOfDay = date.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant();

        if (StringUtils.isBlank(clientUsername)) {
            log.info("Getting {} logs", date);
            return apiLogRepository.findByCreatedAtBetween(startOfDay, endOfDay, pageable)
                    .map(this::toResponse);
        }

        Client client = clientRepository.findByUsername(clientUsername)
                .orElseThrow(() -> new UsernameNotFoundException("Client not found"));

        log.info("Getting {} logs for client {}", date, clientUsername);
        return apiLogRepository.findByClientAndCreatedAtBetween(client, startOfDay, endOfDay, pageable)
                .map(this::toResponse);
    }

    private ApiLogResponse toResponse(ApiLog log) {
        return ApiLogResponse.builder()
                .method(log.getMethod())
                .endpoint(log.getEndpoint())
                .status(log.getStatus())
                .createdAt(log.getCreatedAt())
                .build();
    }
}
