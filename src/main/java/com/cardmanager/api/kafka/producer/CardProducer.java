package com.cardmanager.api.kafka.producer;

import com.cardmanager.api.model.dto.CardDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class CardProducer {
    private final KafkaTemplate<String, CardDto> kafkaTemplate;

    public void send(CardDto card) {
        log.info("Sending card to Kafka: batch={}, client={}", card.batchNumber(), card.clientUsername());
        try {
            kafkaTemplate.send("cards-topic", card);
            log.debug("Card sent successfully with lineIdentifier {}", card.lineIdentifier());
        } catch (Exception e) {
            log.error("Failed to send card to Kafka", e);
        }
    }
}