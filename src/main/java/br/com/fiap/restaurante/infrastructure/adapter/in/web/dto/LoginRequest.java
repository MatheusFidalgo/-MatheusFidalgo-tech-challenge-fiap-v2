package br.com.fiap.restaurante.infrastructure.adapter.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Dados para validacao de login")
public record LoginRequest(

        @Schema(example = "maria.silva")
        @NotBlank
        String login,

        @Schema(example = "senhaSegura123")
        @NotBlank
        String password
) { }
