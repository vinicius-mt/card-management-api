package com.cardmanager.api.controller.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class ApiLogResponse {
    private String method;
    private String endpoint;
    private int status;
    private Instant createdAt = Instant.now();
}
