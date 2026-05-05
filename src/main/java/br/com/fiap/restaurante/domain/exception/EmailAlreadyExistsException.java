package br.com.fiap.restaurante.domain.exception;

public class EmailAlreadyExistsException extends DomainException {
    public EmailAlreadyExistsException(String email) {
        super("E-mail ja cadastrado: " + email);
    }
}
