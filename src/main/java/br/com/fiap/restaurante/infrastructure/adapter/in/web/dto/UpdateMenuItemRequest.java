package br.com.fiap.restaurante.infrastructure.adapter.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

@Schema(description = "Dados para atualizacao de um item do cardapio")
public record UpdateMenuItemRequest(

        @NotBlank @Size(min = 2, max = 120)
        String name,

        @NotBlank @Size(max = 500)
        String description,

        @NotNull @DecimalMin(value = "0.0", inclusive = false) @Digits(integer = 8, fraction = 2)
        BigDecimal price,

        @NotNull
        Boolean availableOnlyAtRestaurant,

        @Size(max = 255)
        String photoPath
) { }
