package br.com.fiap.restaurante.domain.model;

import java.util.Objects;
import java.util.UUID;

/**
 * Entidade de dominio que representa um TIPO de usuario (ex: "Cliente",
 * "Dono de Restaurante"). A partir da Fase 2 deixou de ser um enum fixo e
 * passou a ser um agregado com CRUD proprio, permitindo cadastrar novos tipos.
 */
public class UserType {

    private UUID id;
    private String name;

    protected UserType() { }

    public UserType(UUID id, String name) {
        this.id = id;
        this.name = name;
    }

    /** Factory para um novo tipo ainda nao persistido. */
    public static UserType of(String name) {
        return new UserType(null, name);
    }

    /** Renomeia o tipo de usuario. */
    public void rename(String name) {
        this.name = name;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getName() { return name; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UserType other)) return false;
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
