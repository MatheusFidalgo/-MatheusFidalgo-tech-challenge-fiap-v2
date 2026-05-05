package br.com.fiap.restaurante.domain.port.in;

import br.com.fiap.restaurante.domain.model.Address;
import br.com.fiap.restaurante.domain.model.UserType;

/**
 * Comando para criacao de usuario. Carrega dados crus, sem coupling com DTO de web.
 */
public record CreateUserCommand(
        String name,
        String email,
        String login,
        String password,
        Address address,
        UserType type
) { }
