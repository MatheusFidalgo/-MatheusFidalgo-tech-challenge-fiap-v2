package br.com.fiap.restaurante.infrastructure.adapter.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados para cadastro de um tipo de usuario")
public record CreateUserTypeRequest(

        @Schema(example = "Dono de Restaurante")
        @NotBlank @Size(min = 2, max = 60)
        String name
) { }
