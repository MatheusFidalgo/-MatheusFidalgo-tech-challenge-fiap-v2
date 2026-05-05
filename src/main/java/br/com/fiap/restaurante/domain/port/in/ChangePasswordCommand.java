package br.com.fiap.restaurante.domain.port.in;

import java.util.UUID;

public record ChangePasswordCommand(
        UUID id,
        String currentPassword,
        String newPassword
) { }
