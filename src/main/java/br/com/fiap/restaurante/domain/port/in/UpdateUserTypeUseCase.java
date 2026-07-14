package br.com.fiap.restaurante.domain.port.in;

import br.com.fiap.restaurante.domain.model.UserType;

public interface UpdateUserTypeUseCase {
    UserType update(UpdateUserTypeCommand command);
}
