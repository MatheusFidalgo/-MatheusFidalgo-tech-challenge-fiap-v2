package br.com.fiap.restaurante.infrastructure.adapter.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;

@Schema(description = "Dados para cadastro de um item do cardapio")
public record CreateMenuItemRequest(

        @Schema(description = "Id de um restaurante existente",
                example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        @NotNull
        UUID restaurantId,

        @Schema(example = "Lasanha a Bolonhesa")
        @NotBlank @Size(min = 2, max = 120)
        String name,

        @Schema(example = "Massa artesanal com molho de tomate e carne moida")
        @NotBlank @Size(max = 500)
        String description,

        @Schema(example = "49.90")
        @NotNull @DecimalMin(value = "0.0", inclusive = false) @Digits(integer = 8, fraction = 2)
        BigDecimal price,

        @Schema(description = "Se true, disponivel apenas para consumo no restaurante", example = "false")
        @NotNull
        Boolean availableOnlyAtRestaurant,

        @Schema(description = "Caminho de armazenamento da foto do prato",
                example = "/imagens/pratos/lasanha.jpg")
        @Size(max = 255)
        String photoPath
) { }
