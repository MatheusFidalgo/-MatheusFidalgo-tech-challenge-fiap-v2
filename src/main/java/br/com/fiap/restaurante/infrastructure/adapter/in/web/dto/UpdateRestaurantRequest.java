package br.com.fiap.restaurante.infrastructure.adapter.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

@Schema(description = "Dados para atualizacao de restaurante")
public record UpdateRestaurantRequest(

        @NotBlank @Size(min = 2, max = 120)
        String name,

        @Valid @NotNull
        AddressDto address,

        @NotBlank @Size(max = 80)
        String cuisineType,

        @NotBlank @Size(max = 120)
        String openingHours,

        @NotNull
        UUID ownerId
) { }
