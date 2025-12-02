package com.cardmanager.api.model.dto;

public record CardDto(String lineIdentifier, String batchNumber, String cardNumberRaw, String clientUsername) {
}