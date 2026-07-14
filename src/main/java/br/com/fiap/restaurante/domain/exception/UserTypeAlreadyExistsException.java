package br.com.fiap.restaurante.domain.exception;

public class UserTypeAlreadyExistsException extends DomainException {
    public UserTypeAlreadyExistsException(String name) {
        super("Tipo de usuario ja cadastrado: " + name);
    }
}
