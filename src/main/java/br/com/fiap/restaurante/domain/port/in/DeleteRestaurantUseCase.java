package br.com.fiap.restaurante.domain.port.in;

import java.util.UUID;

public interface DeleteRestaurantUseCase {
    void delete(UUID id);
}
