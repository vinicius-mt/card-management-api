package com.cardmanager.api.service.impl;

import com.cardmanager.api.controller.response.CardInsertResponse;
import com.cardmanager.api.controller.response.CardResponse;
import com.cardmanager.api.controller.response.CardsBatchResponse;
import com.cardmanager.api.controller.response.CardsBatchResponse.CardError;
import com.cardmanager.api.kafka.producer.CardProducer;
import com.cardmanager.api.model.dto.CardDto;
import com.cardmanager.api.model.entity.Client;
import com.cardmanager.api.repository.CardRepository;
import com.cardmanager.api.repository.ClientRepository;
import com.cardmanager.api.service.ICardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

import static java.time.LocalDateTime.now;
import static java.time.format.DateTimeFormatter.ofPattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class CardServiceImpl implements ICardService {
    private final CardRepository cardRepository;
    private final ClientRepository clientRepository;
    private final CardProducer cardProducer;

    @Override
    public CardInsertResponse addCard(String cardNumber, Authentication authentication) {
        Client client = getClient(authentication);
        String lastFourDigits = cardNumber.substring(cardNumber.length() - 4);

        cardRepository.findByCardNumberLast4AndClient(lastFourDigits, client)
                .ifPresent(existing -> {
                    throw new IllegalArgumentException("Card with these last 4 digits already exists for this client");
                });

        String lineIdentifier = now().format(ofPattern("yyyyMMddHHmmssSSS"));

        CardDto cardDto = new CardDto(lineIdentifier, "ManualAdded", cardNumber, client.getUsername());
        cardProducer.send(cardDto);

        return CardInsertResponse.builder()
                .message("Card successfully created")
                .build();
    }

    @Override
    public CardsBatchResponse addCardsFromFile(MultipartFile file, Authentication authentication) {
        Client client = getClient(authentication);

        String batchNumber = null;
        List<String> addedCards = new ArrayList<>();
        List<CardError> errors = new ArrayList<>();

        log.info("Processing file upload for client {}", client.getUsername());
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
            log.debug("Reading file {}", file.getOriginalFilename());
            String line;

            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (lineNumber == 1) {
                    batchNumber = line.substring(37, 45).trim();
                    if (cardRepository.existsByBatchNumber(batchNumber)) {
                        throw new IllegalStateException("Batch already exists. Create a new one.");
                    }
                    continue;
                }

                if (line.startsWith("LOTE")) continue;
                if (line.startsWith("C")) {
                    String lineIdentifier = line.substring(0, 8).trim();
                    String cardNumberRaw = line.substring(8, Math.min(line.length(), 27)).trim();
                    String last4Numbers = cardNumberRaw.substring(Math.max(0, cardNumberRaw.length() - 4));

                    if (cardRepository.findByCardNumberLast4AndClient(last4Numbers, client).isPresent()) {
                        errors.add(new CardError(last4Numbers, "Card already exists"));
                        continue;
                    }

                    if (!cardNumberRaw.isEmpty()) {
                        CardDto cardDto = new CardDto(lineIdentifier, batchNumber, cardNumberRaw, client.getUsername());
                        cardProducer.send(cardDto);
                        addedCards.add(last4Numbers);
                    }
                }
            }
        } catch (IOException e) {
            log.error("Failed to read file", e);
            throw new RuntimeException("Error reading file", e);
        }
        return CardsBatchResponse.builder()
                .batchNumber(batchNumber)
                .addedCards(addedCards)
                .errors(errors)
                .build();
    }

    private Client getClient(Authentication authentication) {
        String username = authentication.getName();
        return clientRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("Client not found"));
    }

    @Override
    public CardResponse findCardByLast4Numbers(String last4Numbers, Authentication authentication) {
        Client client = getClient(authentication);
        log.info("Searching card with last 4 numbers {} for client {}", last4Numbers, client.getUsername());
        return cardRepository.findByCardNumberLast4AndClient(last4Numbers, client).map(card -> CardResponse.builder().uniqueId(card.getUniqueId()).build()).orElseThrow(() -> new RuntimeException("Card not found"));
    }
}