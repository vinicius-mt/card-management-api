package com.cardmanager.api.controller;

import com.cardmanager.api.controller.response.CardInsertResponse;
import com.cardmanager.api.controller.response.CardResponse;
import com.cardmanager.api.controller.response.CardsBatchResponse;
import com.cardmanager.api.service.ICardService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.multipart.MultipartFile;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(SpringExtension.class)
@WebMvcTest(CardController.class)
class CardControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @MockBean
    private ICardService cardService;

    @Test
    @WithMockUser(username = "john", roles = {"CLIENT"})
    void shouldTestInsertCard() throws Exception {
        Mockito.when(cardService.addCard(eq("1234567812345678"), any())).thenReturn(CardInsertResponse.builder().message("ok").build());
        String json = "{\"cardNumber\":\"1234567812345678\"}";
        mockMvc.perform(post("/api/cards").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(content().json("{\"message\":\"ok\"}"));

    }

    @Test
    @WithMockUser(username = "john", roles = {"CLIENT"})
    void shouldTestGetCard() throws Exception {
        CardResponse response = CardResponse.builder().uniqueId("UID123").build();
        Mockito.when(cardService.findCardByLast4Numbers(eq("5678"), any())).thenReturn(response);

        mockMvc.perform(get("/api/cards?last4Numbers=5678"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uniqueId").value("UID123"));
    }

    @Test
    @WithMockUser(username = "john", roles = {"CLIENT"})
    void shouldTestInsertCardsFromFile() throws Exception {
        CardsBatchResponse response = CardsBatchResponse.builder().batchNumber("LOTE001").build();
        Mockito.when(cardService.addCardsFromFile(any(MultipartFile.class), any())).thenReturn(response);
        mockMvc.perform(multipart("/api/cards/batch")
                        .file("file", "HEADER\nLOTE001\nC000000112345678901234".getBytes())
                        .with(csrf()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.batchNumber").value("LOTE001"));
    }
}