package br.com.fiap.restaurante.domain.model;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class RestaurantTest {

    private Address address() {
        return new Address("Rua A", "10", null, "Sao Paulo", "SP", "01000-000");
    }

    @Test
    void create_preencheCampos() {
        UUID owner = UUID.randomUUID();
        Restaurant r = Restaurant.create("Cantina", address(), "Italiana", "11-23h", owner);

        assertThat(r.getId()).isNull();
        assertThat(r.getName()).isEqualTo("Cantina");
        assertThat(r.getAddress()).isEqualTo(address());
        assertThat(r.getCuisineType()).isEqualTo("Italiana");
        assertThat(r.getOpeningHours()).isEqualTo("11-23h");
        assertThat(r.getOwnerId()).isEqualTo(owner);
        assertThat(r.getLastUpdatedAt()).isNotNull();
    }

    @Test
    void updateInfo_atualizaCampos() {
        Restaurant r = Restaurant.create("Cantina", address(), "Italiana", "11-23h", UUID.randomUUID());
        UUID novoDono = UUID.randomUUID();
        Address novo = new Address("Rua B", "5", null, "Rio", "RJ", "20000-000");
        r.updateInfo("Trattoria", novo, "Mediterranea", "12-00h", novoDono);

        assertThat(r.getName()).isEqualTo("Trattoria");
        assertThat(r.getAddress()).isEqualTo(novo);
        assertThat(r.getCuisineType()).isEqualTo("Mediterranea");
        assertThat(r.getOpeningHours()).isEqualTo("12-00h");
        assertThat(r.getOwnerId()).isEqualTo(novoDono);
    }

    @Test
    void setId_defineId() {
        Restaurant r = Restaurant.create("Cantina", address(), "Italiana", "11-23h", UUID.randomUUID());
        UUID id = UUID.randomUUID();
        r.setId(id);
        assertThat(r.getId()).isEqualTo(id);
    }
}
