package com.cardmanager.api.service;

import com.cardmanager.api.controller.request.ClientRequest;
import com.cardmanager.api.controller.response.ClientResponse;
import com.cardmanager.api.security.MyToken;
import jakarta.annotation.Nullable;

public interface IClientService {
    @Nullable
    ClientResponse addClient(ClientRequest client);

    @Nullable MyToken clientLogin(ClientRequest client);
}
