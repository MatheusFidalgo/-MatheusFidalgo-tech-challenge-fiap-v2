package br.com.fiap.restaurante.domain.port.in;

import br.com.fiap.restaurante.domain.model.User;

import java.util.UUID;

/**
 * Associa um tipo de usuario existente a um usuario existente.
 */
public interface AssignUserTypeUseCase {
    User assignType(UUID userId, UUID userTypeId);
}
