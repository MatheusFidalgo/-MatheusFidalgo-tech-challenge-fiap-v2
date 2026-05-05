package br.com.fiap.restaurante.infrastructure.adapter.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Endereco do usuario")
public record AddressDto(

        @Schema(example = "Av. Paulista")
        @NotBlank @Size(max = 120)
        String street,

        @Schema(example = "1578")
        @NotBlank @Size(max = 10)
        String number,

        @Schema(example = "Apto 21")
        @Size(max = 60)
        String complement,

        @Schema(example = "Sao Paulo")
        @NotBlank @Size(max = 80)
        String city,

        @Schema(example = "SP")
        @NotBlank @Size(min = 2, max = 2)
        String state,

        @Schema(example = "01310-200")
        @NotBlank @Size(max = 12)
        String zipCode
) { }
