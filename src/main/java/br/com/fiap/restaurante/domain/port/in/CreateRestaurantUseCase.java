package br.com.fiap.restaurante.domain.port.in;

import br.com.fiap.restaurante.domain.model.Restaurant;

public interface CreateRestaurantUseCase {
    Restaurant create(CreateRestaurantCommand command);
}
