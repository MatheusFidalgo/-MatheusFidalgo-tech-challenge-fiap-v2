package br.com.fiap.restaurante.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(
        name = "user_types",
        uniqueConstraints = @UniqueConstraint(name = "uk_user_types_name", columnNames = "name")
)
public class UserTypeEntity {

    @Id
    @GeneratedValue
    @Column(columnDefinition = "uuid")
    private UUID id;

    @Column(nullable = false, length = 60)
    private String name;

    public UserTypeEntity() { }

    public UserTypeEntity(UUID id, String name) {
        this.id = id;
        this.name = name;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
