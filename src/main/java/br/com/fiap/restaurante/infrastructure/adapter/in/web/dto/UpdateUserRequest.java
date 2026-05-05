package br.com.fiap.restaurante.infrastructure.adapter.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

@Schema(description = "Dados para atualizacao de usuario (NAO inclui senha)")
public record UpdateUserRequest(

        @NotBlank @Size(min = 2, max = 120)
        String name,

        @NotBlank @Email @Size(max = 150)
        String email,

        @NotBlank @Size(min = 3, max = 60)
        String login,

        @Valid @NotNull
        AddressDto address
) { }
