package br.com.fiap.restaurante.domain.port.in;

import br.com.fiap.restaurante.domain.model.User;

public interface UpdateUserUseCase {
    User update(UpdateUserCommand command);
}
