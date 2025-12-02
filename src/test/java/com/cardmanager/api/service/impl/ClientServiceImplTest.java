package com.cardmanager.api.service.impl;

import com.cardmanager.api.controller.request.ClientRequest;
import com.cardmanager.api.controller.response.ClientResponse;
import com.cardmanager.api.model.entity.Client;
import com.cardmanager.api.repository.ClientRepository;
import com.cardmanager.api.security.MyToken;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientServiceImplTest {
    @Mock
    private ClientRepository clientRepository;
    @InjectMocks
    private ClientServiceImpl clientService;

    @Test
    void shouldAddClient() {
        ClientRequest request = new ClientRequest();
        request.setUsername("john");
        request.setPassword("plainPassword");

        when(clientRepository.save(any(Client.class))).thenAnswer(invocation -> {
            Client c = invocation.getArgument(0);
            c.setId(1L);
            c.setCreatedAt(Instant.now());
            return c;
        });
        when(clientRepository.findById(1L)).thenReturn(Optional.of(
                Client.builder()
                        .id(1L)
                        .username("john")
                        .passwordHash(new BCryptPasswordEncoder().encode("plainPassword"))
                        .createdAt(Instant.now())
                        .build()
        ));

        ClientResponse saved = clientService.addClient(request);

        assertNotNull(saved);
        Client stored = clientRepository.findById(saved.getId()).orElseThrow();
        assertNotEquals("plainPassword", stored.getPasswordHash());
        assertTrue(new BCryptPasswordEncoder().matches("plainPassword", stored.getPasswordHash()));
        verify(clientRepository, times(1)).save(any(Client.class));
    }

    @Test
    void shouldTestClientLogin() {
        Client stored = Client.builder()
                .username("john")
                .passwordHash(new BCryptPasswordEncoder().encode("secret"))
                .build();

        when(clientRepository.findByUsername("john")).thenReturn(Optional.of(stored));

        ClientRequest login = ClientRequest.builder()
                .username("john")
                .password("secret")
                .build();

        MyToken token = clientService.clientLogin(login);

        assertNotNull(token);
        verify(clientRepository, times(1)).findByUsername("john");
    }

    @Test
    void shouldThrowErrorWhenClientLoginWithWrongPassword() {
        Client stored = Client.builder()
                .username("john")
                .passwordHash(new BCryptPasswordEncoder().encode("secret"))
                .build();

        when(clientRepository.findByUsername("john")).thenReturn(Optional.of(stored));

        ClientRequest login = ClientRequest.builder()
                .username("john")
                .password("wrongPassword")
                .build();

        assertThrows(RuntimeException.class, () -> clientService.clientLogin(login));
    }

    @Test
    void shouldThrowErrorWithUnknownClient() {
        when(clientRepository.findByUsername("unknown")).thenReturn(Optional.empty());

        ClientRequest login = ClientRequest.builder()
                .username("unknown")
                .password("1234")
                .build();

        assertThrows(UsernameNotFoundException.class, () -> clientService.clientLogin(login));
    }
}