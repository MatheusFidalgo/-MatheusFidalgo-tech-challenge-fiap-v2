package br.com.fiap.restaurante.domain.port.in;

import br.com.fiap.restaurante.domain.model.UserType;

import java.util.List;
import java.util.UUID;

public interface FindUserTypeUseCase {
    UserType findById(UUID id);
    List<UserType> findAll();
}
