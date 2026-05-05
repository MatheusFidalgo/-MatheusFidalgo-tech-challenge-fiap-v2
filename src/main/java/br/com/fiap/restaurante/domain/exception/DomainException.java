package br.com.fiap.restaurante.domain.exception;

/**
 * Excecao base do dominio. Subclasses representam erros de regra de negocio.
 */
public abstract class DomainException extends RuntimeException {
    protected DomainException(String message) {
        super(message);
    }
}
