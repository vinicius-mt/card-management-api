package com.cardmanager.api.controller;

import com.cardmanager.api.controller.request.ClientRequest;
import com.cardmanager.api.controller.response.ClientResponse;
import com.cardmanager.api.security.MyToken;
import com.cardmanager.api.service.IClientService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/client")
@RequiredArgsConstructor
public class ClientController {
    private final IClientService clientService;

    @PostMapping("/new-client")
    public ResponseEntity<ClientResponse> addClient(@RequestBody ClientRequest client) {
        return ResponseEntity.status(201).body(clientService.addClient(client));
    }

    @PostMapping("/login")
    public ResponseEntity<MyToken> loging(@RequestBody ClientRequest client) {
        return ResponseEntity.ok(clientService.clientLogin(client));
    }
}