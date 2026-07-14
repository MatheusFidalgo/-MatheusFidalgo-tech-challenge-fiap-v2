package br.com.fiap.restaurante.infrastructure.adapter.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(description = "Resposta de validacao de login")
public record LoginResponse(
        boolean authenticated,
        UUID userId,
        String name,
        String type,
        String message
) {
    public static LoginResponse success(UUID id, String name, String typeName) {
        return new LoginResponse(true, id, name, typeName, "Login valido");
    }
}
