package br.com.fiap.restaurante.infrastructure.adapter.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.UUID;

@Schema(description = "Dados para cadastro de novo usuario")
public record CreateUserRequest(

        @Schema(example = "Maria Silva")
        @NotBlank @Size(min = 2, max = 120)
        String name,

        @Schema(example = "maria@email.com")
        @NotBlank @Email @Size(max = 150)
        String email,

        @Schema(example = "maria.silva")
        @NotBlank @Size(min = 3, max = 60)
        String login,

        @Schema(example = "senhaSegura123")
        @NotBlank @Size(min = 6, max = 100)
        String password,

        @Schema(description = "Id de um tipo de usuario existente",
                example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        @NotNull
        UUID userTypeId,

        @Valid @NotNull
        AddressDto address
) { }
