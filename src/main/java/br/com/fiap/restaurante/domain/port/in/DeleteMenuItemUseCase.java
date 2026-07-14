package br.com.fiap.restaurante.domain.port.in;

import java.util.UUID;

public interface DeleteMenuItemUseCase {
    void delete(UUID id);
}
