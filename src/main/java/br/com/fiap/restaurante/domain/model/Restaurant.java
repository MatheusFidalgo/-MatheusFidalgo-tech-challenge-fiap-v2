package br.com.fiap.restaurante.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entidade de dominio que representa um restaurante cadastrado no sistema.
 * O dono e referenciado pelo id de um usuario existente (ownerId).
 */
public class Restaurant {

    private UUID id;
    private String name;
    private Address address;
    private String cuisineType;
    private String openingHours;
    private UUID ownerId;
    private LocalDateTime lastUpdatedAt;

    protected Restaurant() { }

    public Restaurant(UUID id, String name, Address address, String cuisineType,
                      String openingHours, UUID ownerId, LocalDateTime lastUpdatedAt) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.cuisineType = cuisineType;
        this.openingHours = openingHours;
        this.ownerId = ownerId;
        this.lastUpdatedAt = lastUpdatedAt;
    }

    public static Restaurant create(String name, Address address, String cuisineType,
                                    String openingHours, UUID ownerId) {
        return new Restaurant(null, name, address, cuisineType, openingHours,
                ownerId, LocalDateTime.now());
    }

    public void updateInfo(String name, Address address, String cuisineType,
                           String openingHours, UUID ownerId) {
        this.name = name;
        this.address = address;
        this.cuisineType = cuisineType;
        this.openingHours = openingHours;
        this.ownerId = ownerId;
        this.lastUpdatedAt = LocalDateTime.now();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getName() { return name; }
    public Address getAddress() { return address; }
    public String getCuisineType() { return cuisineType; }
    public String getOpeningHours() { return openingHours; }
    public UUID getOwnerId() { return ownerId; }
    public LocalDateTime getLastUpdatedAt() { return lastUpdatedAt; }
}
