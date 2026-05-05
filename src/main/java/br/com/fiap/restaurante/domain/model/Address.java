package br.com.fiap.restaurante.domain.model;

import java.util.Objects;

/**
 * Value Object que representa o endereco de um usuario.
 * Imutavel, sem dependencias de framework.
 */
public final class Address {

    private final String street;
    private final String number;
    private final String complement;
    private final String city;
    private final String state;
    private final String zipCode;

    public Address(String street, String number, String complement,
                   String city, String state, String zipCode) {
        this.street = street;
        this.number = number;
        this.complement = complement;
        this.city = city;
        this.state = state;
        this.zipCode = zipCode;
    }

    public String getStreet() { return street; }
    public String getNumber() { return number; }
    public String getComplement() { return complement; }
    public String getCity() { return city; }
    public String getState() { return state; }
    public String getZipCode() { return zipCode; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Address other)) return false;
        return Objects.equals(street, other.street)
                && Objects.equals(number, other.number)
                && Objects.equals(complement, other.complement)
                && Objects.equals(city, other.city)
                && Objects.equals(state, other.state)
                && Objects.equals(zipCode, other.zipCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(street, number, complement, city, state, zipCode);
    }
}
