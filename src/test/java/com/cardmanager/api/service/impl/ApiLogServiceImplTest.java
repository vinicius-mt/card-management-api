package com.cardmanager.api.service.impl;

import com.cardmanager.api.controller.response.ApiLogResponse;
import com.cardmanager.api.model.entity.ApiLog;
import com.cardmanager.api.model.entity.Client;
import com.cardmanager.api.repository.ApiLogRepository;
import com.cardmanager.api.repository.ClientRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApiLogServiceImplTest {

    @Mock
    private ApiLogRepository apiLogRepository;

    @Mock
    private ClientRepository clientRepository;

    @InjectMocks
    private ApiLogServiceImpl apiLogService;

    @Test
    void shouldGetLogsByDateWithoutClient() {
        LocalDate date = LocalDate.of(2025, 12, 1);
        Pageable pageable = Pageable.unpaged();

        ApiLog log = new ApiLog();
        log.setMethod("GET");
        log.setEndpoint("/api/test");
        log.setStatus(200);
        log.setCreatedAt(Instant.now());

        Page<ApiLog> page = new PageImpl<>(Collections.singletonList(log));

        when(apiLogRepository.findByCreatedAtBetween(any(), any(), eq(pageable))).thenReturn(page);

        Page<ApiLogResponse> result = apiLogService.getLogs(null, date, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("GET", result.getContent().get(0).getMethod());
        verify(apiLogRepository, times(1)).findByCreatedAtBetween(any(), any(), eq(pageable));
        verifyNoInteractions(clientRepository);
    }

    @Test
    void shouldGetLogsByClientAndDate() {
        LocalDate date = LocalDate.of(2025, 12, 1);
        Pageable pageable = Pageable.unpaged();

        Client client = new Client();
        client.setUsername("john");

        ApiLog log = new ApiLog();
        log.setMethod("POST");
        log.setEndpoint("/api/client/login");
        log.setStatus(201);
        log.setCreatedAt(Instant.now());

        Page<ApiLog> page = new PageImpl<>(Collections.singletonList(log));

        when(clientRepository.findByUsername("john")).thenReturn(Optional.of(client));
        when(apiLogRepository.findByClientAndCreatedAtBetween(eq(client), any(), any(), eq(pageable))).thenReturn(page);

        Page<ApiLogResponse> result = apiLogService.getLogs("john", date, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("POST", result.getContent().get(0).getMethod());
        assertEquals("/api/client/login", result.getContent().get(0).getEndpoint());
        verify(clientRepository, times(1)).findByUsername("john");
        verify(apiLogRepository, times(1)).findByClientAndCreatedAtBetween(eq(client), any(), any(), eq(pageable));
    }

    @Test
    void shouldThrowErrorWhenClientNotFound() {
        LocalDate date = LocalDate.of(2025, 12, 1);
        Pageable pageable = Pageable.unpaged();

        when(clientRepository.findByUsername("unknown")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class,
                () -> apiLogService.getLogs("unknown", date, pageable));

        verify(clientRepository, times(1)).findByUsername("unknown");
        verifyNoInteractions(apiLogRepository);
    }
}
