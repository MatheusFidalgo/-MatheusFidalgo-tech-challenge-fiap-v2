package br.com.fiap.restaurante.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entidade de dominio que representa um usuario do sistema.
 * Pode ser do tipo CUSTOMER (cliente) ou RESTAURANT_OWNER (dono de restaurante).
 *
 * Inclui factory methods para criar cada tipo de usuario, demonstrando
 * encapsulamento e expressando intencao de forma clara (Tell, Don't Ask).
 */
public class User {

    private UUID id;
    private String name;
    private String email;
    private String login;
    private String password;
    private LocalDateTime lastUpdatedAt;
    private Address address;
    private UserType type;

    protected User() { }

    public User(UUID id, String name, String email, String login,
                String password, LocalDateTime lastUpdatedAt,
                Address address, UserType type) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.login = login;
        this.password = password;
        this.lastUpdatedAt = lastUpdatedAt;
        this.address = address;
        this.type = type;
    }

    /** Factory para um cliente. */
    public static User customer(String name, String email, String login,
                                String password, Address address) {
        return new User(null, name, email, login, password,
                LocalDateTime.now(), address, UserType.CUSTOMER);
    }

    /** Factory para um dono de restaurante. */
    public static User restaurantOwner(String name, String email, String login,
                                       String password, Address address) {
        return new User(null, name, email, login, password,
                LocalDateTime.now(), address, UserType.RESTAURANT_OWNER);
    }

    /** Atualiza dados gerais (sem tocar na senha) e marca data de alteracao. */
    public void updateInfo(String name, String email, String login, Address address) {
        this.name = name;
        this.email = email;
        this.login = login;
        this.address = address;
        this.lastUpdatedAt = LocalDateTime.now();
    }

    /** Troca a senha (espera senha ja com hash) e marca data de alteracao. */
    public void changePassword(String hashedPassword) {
        this.password = hashedPassword;
        this.lastUpdatedAt = LocalDateTime.now();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getLogin() { return login; }
    public String getPassword() { return password; }
    public LocalDateTime getLastUpdatedAt() { return lastUpdatedAt; }
    public Address getAddress() { return address; }
    public UserType getType() { return type; }
}
