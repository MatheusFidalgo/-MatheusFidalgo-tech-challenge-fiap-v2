package br.com.fiap.restaurante.infrastructure.adapter.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "Dados de retorno de restaurante")
public record RestaurantResponse(
        UUID id,
        String name,
        AddressDto address,
        String cuisineType,
        String openingHours,
        UUID ownerId,
        LocalDateTime lastUpdatedAt
) { }
