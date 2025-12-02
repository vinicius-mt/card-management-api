package com.cardmanager.api.service;

import com.cardmanager.api.controller.response.CardInsertResponse;
import com.cardmanager.api.controller.response.CardResponse;
import com.cardmanager.api.controller.response.CardsBatchResponse;
import org.springframework.security.core.Authentication;
import org.springframework.web.multipart.MultipartFile;

public interface ICardService {
    CardInsertResponse addCard(String cardNumber, Authentication authentication);

    CardResponse findCardByLast4Numbers(String last4Numbers, Authentication authentication);

    CardsBatchResponse addCardsFromFile(MultipartFile file, Authentication authentication);
}
