package br.com.fiap.restaurante.domain.port.in;

import br.com.fiap.restaurante.domain.model.MenuItem;

public interface CreateMenuItemUseCase {
    MenuItem create(CreateMenuItemCommand command);
}
