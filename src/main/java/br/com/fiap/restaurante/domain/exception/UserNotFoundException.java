package br.com.fiap.restaurante.domain.exception;

import java.util.UUID;

public class UserNotFoundException extends DomainException {
    public UserNotFoundException(UUID id) {
        super("Usuario nao encontrado com id: " + id);
    }
    public UserNotFoundException(String message) {
        super(message);
    }
}
