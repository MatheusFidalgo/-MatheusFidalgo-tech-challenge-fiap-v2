package br.com.fiap.restaurante.infrastructure.adapter.in.web.dto;

import br.com.fiap.restaurante.domain.model.UserType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "Dados de retorno de usuario (sem senha)")
public record UserResponse(
        UUID id,
        String name,
        String email,
        String login,
        UserType type,
        LocalDateTime lastUpdatedAt,
        AddressDto address
) { }
