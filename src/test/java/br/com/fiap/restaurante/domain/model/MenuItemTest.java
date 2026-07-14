package br.com.fiap.restaurante.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class MenuItemTest {

    @Test
    void create_preencheCampos() {
        UUID rest = UUID.randomUUID();
        MenuItem m = MenuItem.create(rest, "Lasanha", "Massa", new BigDecimal("49.90"), true, "/fotos/l.jpg");

        assertThat(m.getId()).isNull();
        assertThat(m.getRestaurantId()).isEqualTo(rest);
        assertThat(m.getName()).isEqualTo("Lasanha");
        assertThat(m.getDescription()).isEqualTo("Massa");
        assertThat(m.getPrice()).isEqualByComparingTo("49.90");
        assertThat(m.isAvailableOnlyAtRestaurant()).isTrue();
        assertThat(m.getPhotoPath()).isEqualTo("/fotos/l.jpg");
        assertThat(m.getLastUpdatedAt()).isNotNull();
    }

    @Test
    void updateInfo_atualizaCampos() {
        MenuItem m = MenuItem.create(UUID.randomUUID(), "Lasanha", "Massa",
                new BigDecimal("49.90"), true, "/fotos/l.jpg");
        m.updateInfo("Nhoque", "Batata", new BigDecimal("39.90"), false, "/fotos/n.jpg");

        assertThat(m.getName()).isEqualTo("Nhoque");
        assertThat(m.getDescription()).isEqualTo("Batata");
        assertThat(m.getPrice()).isEqualByComparingTo("39.90");
        assertThat(m.isAvailableOnlyAtRestaurant()).isFalse();
        assertThat(m.getPhotoPath()).isEqualTo("/fotos/n.jpg");
    }

    @Test
    void setId_defineId() {
        MenuItem m = MenuItem.create(UUID.randomUUID(), "Lasanha", "Massa",
                new BigDecimal("49.90"), true, null);
        UUID id = UUID.randomUUID();
        m.setId(id);
        assertThat(m.getId()).isEqualTo(id);
    }
}
