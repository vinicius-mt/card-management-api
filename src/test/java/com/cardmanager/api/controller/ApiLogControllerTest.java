package com.cardmanager.api.controller;

import com.cardmanager.api.controller.response.ApiLogResponse;
import com.cardmanager.api.service.IApiLogService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(SpringExtension.class)
@WebMvcTest(ApiLogController.class)
class ApiLogControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private IApiLogService apiLogService;

    @Test
    @WithMockUser(username = "john", roles = {"CLIENT"})
    void shouldTestGetLogsByDate() throws Exception {
        ApiLogResponse logResponse = ApiLogResponse.builder()
                .method("GET")
                .endpoint("/api/test")
                .status(200)
                .createdAt(Instant.now())
                .build();

        Page<ApiLogResponse> page = new PageImpl<>(Collections.singletonList(logResponse));

        Mockito.when(apiLogService.getLogs(eq(null), eq(LocalDate.of(2025, 12, 1)), any(Pageable.class)))
                .thenReturn(page);

        mockMvc.perform(get("/api/logs").param("date", "2025-12-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    @WithMockUser(username = "john", roles = {"CLIENT"})
    void shouldTestGetLogsByClientAndDate() throws Exception {
        ApiLogResponse logResponse = ApiLogResponse.builder()
                .method("POST")
                .endpoint("/api/client/login")
                .status(201)
                .createdAt(Instant.now())
                .build();

        Page<ApiLogResponse> page = new PageImpl<>(Collections.singletonList(logResponse));

        Mockito.when(apiLogService.getLogs(eq("john"), eq(LocalDate.of(2025, 12, 1)), any(Pageable.class)))
                .thenReturn(page);

        mockMvc.perform(get("/api/logs")
                        .param("client", "john")
                        .param("date", "2025-12-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    void shouldReturnUnauthorized() throws Exception {
        Page<ApiLogResponse> page = new PageImpl<>(Collections.emptyList());

        Mockito.when(apiLogService.getLogs(eq(null), eq(LocalDate.of(2025, 12, 1)), any(Pageable.class)))
                .thenReturn(page);

        mockMvc.perform(get("/api/logs").param("date", "2025-12-01"))
                .andExpect(status().isUnauthorized());
    }
}
