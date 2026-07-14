package br.com.fiap.restaurante.domain.exception;

import java.util.UUID;

public class UserTypeNotFoundException extends DomainException {
    public UserTypeNotFoundException(UUID id) {
        super("Tipo de usuario nao encontrado com id: " + id);
    }
}
