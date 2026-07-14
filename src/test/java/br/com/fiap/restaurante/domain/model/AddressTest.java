package br.com.fiap.restaurante.domain.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AddressTest {

    @Test
    void getters_retornamValores() {
        Address a = new Address("Rua A", "10", "ap 1", "Sao Paulo", "SP", "01000-000");
        assertThat(a.getStreet()).isEqualTo("Rua A");
        assertThat(a.getNumber()).isEqualTo("10");
        assertThat(a.getComplement()).isEqualTo("ap 1");
        assertThat(a.getCity()).isEqualTo("Sao Paulo");
        assertThat(a.getState()).isEqualTo("SP");
        assertThat(a.getZipCode()).isEqualTo("01000-000");
    }

    @Test
    void equals_eHashCode() {
        Address a = new Address("Rua A", "10", "ap 1", "Sao Paulo", "SP", "01000-000");
        Address b = new Address("Rua A", "10", "ap 1", "Sao Paulo", "SP", "01000-000");
        Address c = new Address("Rua B", "10", "ap 1", "Sao Paulo", "SP", "01000-000");

        assertThat(a).isEqualTo(b).hasSameHashCodeAs(b);
        assertThat(a).isNotEqualTo(c);
        assertThat(a).isEqualTo(a);
        assertThat(a).isNotEqualTo(null);
        assertThat(a).isNotEqualTo("x");
    }
}
