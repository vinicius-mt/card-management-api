package com.cardmanager.api.controller;

import com.cardmanager.api.controller.request.CardRequest;
import com.cardmanager.api.controller.response.CardInsertResponse;
import com.cardmanager.api.controller.response.CardResponse;
import com.cardmanager.api.controller.response.CardsBatchResponse;
import com.cardmanager.api.service.ICardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Slf4j
@RestController
@RequestMapping("/api/cards")
@RequiredArgsConstructor
public class CardController {
    private final ICardService cardService;

    @PostMapping
    public ResponseEntity<CardInsertResponse> addCard(@RequestBody CardRequest request, Authentication authentication) {
        CardInsertResponse response = cardService.addCard(request.getCardNumber(), authentication);
        return ResponseEntity.status(201).body(response);
    }

    @GetMapping
    public ResponseEntity<CardResponse> getCard(@RequestParam String last4Numbers, Authentication authentication) {
        log.info("Getting card with last 4 numbers {}", last4Numbers);
        CardResponse response = cardService.findCardByLast4Numbers(last4Numbers, authentication);
        log.info("Returning card with uniqueId {}", response.getUniqueId());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/batch")
    public ResponseEntity<CardsBatchResponse> insertCardsFromFile(
            @RequestParam("file") MultipartFile file,
            Authentication authentication) throws IOException {
        CardsBatchResponse response = cardService.addCardsFromFile(file, authentication);
        return ResponseEntity.status(201).body(response);
    }
}
