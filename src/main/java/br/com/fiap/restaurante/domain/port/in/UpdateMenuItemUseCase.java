package br.com.fiap.restaurante.domain.port.in;

import br.com.fiap.restaurante.domain.model.MenuItem;

public interface UpdateMenuItemUseCase {
    MenuItem update(UpdateMenuItemCommand command);
}
