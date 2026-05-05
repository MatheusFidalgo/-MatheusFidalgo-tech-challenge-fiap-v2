package br.com.fiap.restaurante.infrastructure.adapter.in.web.dto;

import br.com.fiap.restaurante.domain.model.UserType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(description = "Resposta de validacao de login")
public record LoginResponse(
        boolean authenticated,
        UUID userId,
        String name,
        UserType type,
        String message
) {
    public static LoginResponse success(UUID id, String name, UserType type) {
        return new LoginResponse(true, id, name, type, "Login valido");
    }
}
