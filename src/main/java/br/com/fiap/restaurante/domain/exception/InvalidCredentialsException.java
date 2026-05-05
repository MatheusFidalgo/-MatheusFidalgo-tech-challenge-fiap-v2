package br.com.fiap.restaurante.domain.exception;

public class InvalidCredentialsException extends DomainException {
    public InvalidCredentialsException() {
        super("Login ou senha invalidos");
    }
}
