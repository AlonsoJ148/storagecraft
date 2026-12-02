package com.storagecraft.storagecraft.service;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import com.storagecraft.storagecraft.dto.MojangProfileDto;

@Service
public class MojangService {

    private final RestClient restClient;

    public MojangService(@Value("${app.mojang.api-url}") String mojangApiUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(mojangApiUrl)
                .build();
    }

    public Optional<MojangProfileDto> buscarPerfilPorUsername(String username) {
        if (username == null || username.isBlank()) {
            return Optional.empty();
        }
        try {
            MojangProfileDto perfil = restClient.get()
                    .uri("/{username}", username.trim())
                    .retrieve()
                    .body(MojangProfileDto.class);
            return Optional.ofNullable(perfil);
        } catch (RestClientResponseException e) {
            return Optional.empty();
        } catch (Exception e) {
            return Optional.empty();
        }
    }
}