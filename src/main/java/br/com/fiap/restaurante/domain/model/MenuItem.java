package br.com.fiap.restaurante.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entidade de dominio que representa um item do cardapio de um restaurante.
 */
public class MenuItem {

    private UUID id;
    private UUID restaurantId;
    private String name;
    private String description;
    private BigDecimal price;
    private boolean availableOnlyAtRestaurant;
    private String photoPath;
    private LocalDateTime lastUpdatedAt;

    protected MenuItem() { }

    public MenuItem(UUID id, UUID restaurantId, String name, String description,
                    BigDecimal price, boolean availableOnlyAtRestaurant,
                    String photoPath, LocalDateTime lastUpdatedAt) {
        this.id = id;
        this.restaurantId = restaurantId;
        this.name = name;
        this.description = description;
        this.price = price;
        this.availableOnlyAtRestaurant = availableOnlyAtRestaurant;
        this.photoPath = photoPath;
        this.lastUpdatedAt = lastUpdatedAt;
    }

    public static MenuItem create(UUID restaurantId, String name, String description,
                                  BigDecimal price, boolean availableOnlyAtRestaurant,
                                  String photoPath) {
        return new MenuItem(null, restaurantId, name, description, price,
                availableOnlyAtRestaurant, photoPath, LocalDateTime.now());
    }

    public void updateInfo(String name, String description, BigDecimal price,
                           boolean availableOnlyAtRestaurant, String photoPath) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.availableOnlyAtRestaurant = availableOnlyAtRestaurant;
        this.photoPath = photoPath;
        this.lastUpdatedAt = LocalDateTime.now();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getRestaurantId() { return restaurantId; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public BigDecimal getPrice() { return price; }
    public boolean isAvailableOnlyAtRestaurant() { return availableOnlyAtRestaurant; }
    public String getPhotoPath() { return photoPath; }
    public LocalDateTime getLastUpdatedAt() { return lastUpdatedAt; }
}
