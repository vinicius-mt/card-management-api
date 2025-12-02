package com.cardmanager.api.controller.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class CardsBatchResponse {
    private String batchNumber;
    private List<String> addedCards;
    private List<CardError> errors;

    @Data
    @Builder(toBuilder = true)
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CardError {
        private String last4Numbers;
        private String reason;
    }
}

