package com.cardmanager.api.controller;

import com.cardmanager.api.controller.request.ClientRequest;
import com.cardmanager.api.controller.response.ClientResponse;
import com.cardmanager.api.security.MyToken;
import com.cardmanager.api.service.IClientService;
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

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(SpringExtension.class)
@WebMvcTest(ClientController.class)
class ClientControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @MockBean
    private IClientService clientService;

    @Test
    @WithMockUser(username = "john", roles = {"USER"})
    void shouldTestAddClient() throws Exception {
        ClientResponse client = ClientResponse.builder().id(1L).username("john").createdAt(Instant.now()).build();
        Mockito.when(clientService.addClient(any(ClientRequest.class))).thenReturn(client);
        String json = "{\"username\":\"john\",\"passwordHash\":\"plainPassword\"}";
        mockMvc.perform(post("/api/client/new-client").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username")
                        .value("john"));
    }

    @Test
    @WithMockUser(username = "john", roles = {"USER"})
    void shouldTestLogin() throws Exception {
        MyToken token = new MyToken("token");
        Mockito.when(clientService.clientLogin(any(ClientRequest.class))).thenReturn(token);
        String json = "{\"username\":\"john\",\"passwordHash\":\"plainPassword\"}";
        mockMvc.perform(post("/api/client/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token")
                        .value("token"));
    }
}