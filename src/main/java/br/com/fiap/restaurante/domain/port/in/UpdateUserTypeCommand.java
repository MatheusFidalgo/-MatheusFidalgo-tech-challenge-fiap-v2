package br.com.fiap.restaurante.domain.port.in;

import java.util.UUID;

public record UpdateUserTypeCommand(UUID id, String name) { }
