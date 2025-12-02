package com.cardmanager.api.kafka.consumer;

import com.cardmanager.api.model.dto.CardDto;
import com.cardmanager.api.model.entity.ApiLog;
import com.cardmanager.api.model.entity.Card;
import com.cardmanager.api.model.entity.Client;
import com.cardmanager.api.repository.ApiLogRepository;
import com.cardmanager.api.repository.CardRepository;
import com.cardmanager.api.repository.ClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;
import java.util.UUID;

import static java.time.Instant.now;

@Component
@RequiredArgsConstructor
public class CardConsumer {

    private final CardRepository cardRepository;
    private final ClientRepository clientRepository;
    private final ApiLogRepository apiLogRepository;

    @Value("${card-number.security.hmac-secret}")
    private String secretKey;

    @KafkaListener(topics = "cards-topic", groupId = "card-group")
    public void consume(CardDto cardDto) {
        Client client = clientRepository.findByUsername(cardDto.clientUsername())
                .orElseThrow(() -> new RuntimeException("Client not found"));

        String encryptedCardNumber = hmacSha256(cardDto.cardNumberRaw(), secretKey);
        Card card = Card.builder()
                .lineIdentifier(cardDto.lineIdentifier())
                .batchNumber(cardDto.batchNumber())
                .cardNumber(encryptedCardNumber)
                .cardNumberLast4(cardDto.cardNumberRaw()
                        .substring(cardDto.cardNumberRaw().length() - 4))
                .uniqueId(UUID.randomUUID().toString())
                .client(client)
                .createdAt(now())
                .build();

        cardRepository.save(card);
        ApiLog log = ApiLog.builder().method("POST").endpoint("/api/cards").status(201).client(client).payloadSummary("Card saved with uniqueId=" + card.getUniqueId()).createdAt(now()).build();
        apiLogRepository.save(log);
    }

    private String hmacSha256(String data, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(secret.getBytes(), "HmacSHA256");
            mac.init(secretKeySpec);
            byte[] hash = mac.doFinal(data.getBytes());
            return Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new RuntimeException("Error while hashing card number", e);
        }
    }
}