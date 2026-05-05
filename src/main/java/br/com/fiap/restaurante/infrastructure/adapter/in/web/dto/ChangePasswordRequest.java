package br.com.fiap.restaurante.infrastructure.adapter.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados para troca de senha")
public record ChangePasswordRequest(

        @Schema(example = "senhaAntiga123")
        @NotBlank
        String currentPassword,

        @Schema(example = "novaSenha456")
        @NotBlank @Size(min = 6, max = 100)
        String newPassword
) { }
