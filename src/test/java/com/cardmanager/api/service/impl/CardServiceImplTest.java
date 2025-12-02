package com.cardmanager.api.service.impl;

import com.cardmanager.api.controller.response.CardResponse;
import com.cardmanager.api.controller.response.CardsBatchResponse;
import com.cardmanager.api.kafka.producer.CardProducer;
import com.cardmanager.api.model.dto.CardDto;
import com.cardmanager.api.model.entity.Card;
import com.cardmanager.api.model.entity.Client;
import com.cardmanager.api.repository.CardRepository;
import com.cardmanager.api.repository.ClientRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CardServiceImplTest {
    @Mock
    private CardRepository cardRepository;
    @Mock
    private ClientRepository clientRepository;
    @Mock
    private CardProducer cardProducer;
    @Mock
    private Authentication authentication;
    @InjectMocks
    private CardServiceImpl cardService;

    @Test
    void shouldAddCard() {
        Client client = new Client();
        client.setUsername("john");

        when(authentication.getName()).thenReturn("john");
        when(clientRepository.findByUsername("john")).thenReturn(Optional.of(client));

        String response = cardService.addCard("1234567812345678", authentication).getMessage();

        assertNotNull(response);
        verify(cardProducer, times(1)).send(any(CardDto.class));
    }

    @Test
    void shouldAddCardsFromFile() throws IOException {
        Client client = new Client();
        client.setUsername("john");

        when(authentication.getName()).thenReturn("john");
        when(clientRepository.findByUsername("john")).thenReturn(Optional.of(client));
        when(cardRepository.existsByBatchNumber("LOTE0001")).thenReturn(false);

        String fileContent = "DESAFIO-HYPERATIVA           20180524LOTE0001000010\nC000000112345678901234\n";
        MultipartFile file = mock(MultipartFile.class);
        when(file.getInputStream()).thenReturn(new ByteArrayInputStream(fileContent.getBytes()));

        CardsBatchResponse response = cardService.addCardsFromFile(file, authentication);

        assertEquals("LOTE0001", response.getBatchNumber());
        verify(cardProducer, atLeastOnce()).send(any(CardDto.class));
    }

    @Test
    void shouldThrowErrorWhenAddCardsFromFileAndBatchAlreadyExists() throws IOException {
        Client client = new Client();
        client.setUsername("john");

        when(authentication.getName()).thenReturn("john");
        when(clientRepository.findByUsername("john")).thenReturn(Optional.of(client));
        when(cardRepository.existsByBatchNumber("LOTE0001")).thenReturn(true);

        String fileContent = "DESAFIO-HYPERATIVA           20180524LOTE0001000010";
        MultipartFile file = mock(MultipartFile.class);
        when(file.getInputStream()).thenReturn(new ByteArrayInputStream(fileContent.getBytes()));

        assertThrows(IllegalStateException.class,
                () -> cardService.addCardsFromFile(file, authentication));
    }



    @Test
    void shouldFindCardByLast4Numbers() {
        Client client = new Client();
        client.setUsername("john");

        Card card = new Card();
        card.setUniqueId("UID123");
        card.setCardNumberLast4("5678");

        when(authentication.getName()).thenReturn("john");
        when(clientRepository.findByUsername("john")).thenReturn(Optional.of(client));
        when(cardRepository.findByCardNumberLast4AndClient("5678", client)).thenReturn(Optional.of(card));

        CardResponse response = cardService.findCardByLast4Numbers("5678", authentication);

        assertEquals("UID123", response.getUniqueId());
    }

    @Test
    void shouldThowNotFoundWhenFindCardByLast4Numbers() {
        Client client = new Client();
        client.setUsername("john");

        when(authentication.getName()).thenReturn("john");
        when(clientRepository.findByUsername("john")).thenReturn(Optional.of(client));
        when(cardRepository.findByCardNumberLast4AndClient("9999", client)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> cardService.findCardByLast4Numbers("9999", authentication));
    }
}