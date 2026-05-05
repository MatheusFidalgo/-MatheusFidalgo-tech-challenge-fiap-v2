package br.com.fiap.restaurante.domain.port.in;

import java.util.UUID;

public interface DeleteUserUseCase {
    void delete(UUID id);
}
