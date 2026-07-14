package br.com.fiap.restaurante.domain.port.in;

import java.util.UUID;

public interface DeleteUserTypeUseCase {
    void delete(UUID id);
}
