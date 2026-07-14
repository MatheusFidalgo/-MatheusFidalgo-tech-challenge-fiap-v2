package br.com.fiap.restaurante.infrastructure.adapter.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

@Schema(description = "Dados para cadastro de restaurante")
public record CreateRestaurantRequest(

        @Schema(example = "Cantina da Nona")
        @NotBlank @Size(min = 2, max = 120)
        String name,

        @Valid @NotNull
        AddressDto address,

        @Schema(example = "Italiana")
        @NotBlank @Size(max = 80)
        String cuisineType,

        @Schema(example = "Seg-Sex 11:00-23:00; Sab-Dom 12:00-00:00")
        @NotBlank @Size(max = 120)
        String openingHours,

        @Schema(description = "Id de um usuario existente que sera o dono",
                example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        @NotNull
        UUID ownerId
) { }
