package com.cardmanager.api.service.impl;

import com.cardmanager.api.controller.request.ClientRequest;
import com.cardmanager.api.controller.response.ClientResponse;
import com.cardmanager.api.model.entity.Client;
import com.cardmanager.api.repository.ClientRepository;
import com.cardmanager.api.security.MyToken;
import com.cardmanager.api.security.TokenUtil;
import com.cardmanager.api.service.IClientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClientServiceImpl implements IClientService {
    private final ClientRepository clientRepository;

    @Override
    public ClientResponse addClient(ClientRequest clientRequest) {
        log.info("Creating new client {}", clientRequest);
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        Client client = Client.builder()
                .username(clientRequest.getUsername())
                .passwordHash(encoder.encode(clientRequest.getPassword()))
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        Client savedClient = clientRepository.save(client);

        return ClientResponse.builder()
                .id(savedClient.getId())
                .username(savedClient.getUsername())
                .createdAt(savedClient.getCreatedAt())
                .build();
    }


    @Override
    public MyToken clientLogin(ClientRequest clientRequest) {
        log.info("Generating token for {}", clientRequest.getUsername());
        Client stored = clientRepository.findByUsername(clientRequest.getUsername()).orElseThrow(() -> new UsernameNotFoundException("Username not found"));
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        if (encoder.matches(clientRequest.getPassword(), stored.getPasswordHash())) {
            return TokenUtil.encode(stored);
        }
        throw new RuntimeException("Unauthorized user");
    }
}