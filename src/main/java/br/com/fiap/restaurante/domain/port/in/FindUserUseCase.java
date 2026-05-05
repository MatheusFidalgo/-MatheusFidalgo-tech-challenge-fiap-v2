package br.com.fiap.restaurante.domain.port.in;

import br.com.fiap.restaurante.domain.model.User;

import java.util.List;
import java.util.UUID;

public interface FindUserUseCase {
    User findById(UUID id);
    List<User> findByName(String name);
    List<User> findAll();
}
