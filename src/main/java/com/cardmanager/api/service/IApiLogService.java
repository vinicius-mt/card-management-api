package com.cardmanager.api.service;

import com.cardmanager.api.controller.response.ApiLogResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

public interface IApiLogService {
    Page<ApiLogResponse> getLogs(String clientUsername, LocalDate date, Pageable pageable);
}
