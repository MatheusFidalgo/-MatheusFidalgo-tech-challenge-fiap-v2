package br.com.fiap.restaurante.domain.exception;

import java.util.UUID;

public class MenuItemNotFoundException extends DomainException {
    public MenuItemNotFoundException(UUID id) {
        super("Item de cardapio nao encontrado com id: " + id);
    }
}
