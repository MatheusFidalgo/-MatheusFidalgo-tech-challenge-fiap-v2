package br.com.fiap.restaurante.infrastructure.adapter.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(description = "Dados de retorno de um tipo de usuario")
public record UserTypeResponse(
        UUID id,
        String name
) { }
