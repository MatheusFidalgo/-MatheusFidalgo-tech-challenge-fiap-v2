package br.com.fiap.restaurante.domain.port.in;

import br.com.fiap.restaurante.domain.model.Address;
import java.util.UUID;

public record UpdateUserCommand(
        UUID id,
        String name,
        String email,
        String login,
        Address address
) { }
