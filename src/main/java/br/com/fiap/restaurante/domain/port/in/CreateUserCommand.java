package br.com.fiap.restaurante.domain.port.in;

import br.com.fiap.restaurante.domain.model.Address;

import java.util.UUID;

/**
 * Comando para criacao de usuario. Carrega o id do tipo de usuario (agregado
 * cadastravel) em vez de um enum fixo.
 */
public record CreateUserCommand(
        String name,
        String email,
        String login,
        String password,
        Address address,
        UUID userTypeId
) { }
