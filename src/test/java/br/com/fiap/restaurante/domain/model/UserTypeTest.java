package br.com.fiap.restaurante.domain.model;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class UserTypeTest {

    @Test
    void of_criaTipoSemId() {
        UserType t = UserType.of("Cliente");
        assertThat(t.getId()).isNull();
        assertThat(t.getName()).isEqualTo("Cliente");
    }

    @Test
    void rename_alteraNome() {
        UserType t = UserType.of("Cliente");
        t.rename("Consumidor");
        assertThat(t.getName()).isEqualTo("Consumidor");
    }

    @Test
    void equals_eHashCode_baseadosNoId() {
        UUID id = UUID.randomUUID();
        UserType a = new UserType(id, "Cliente");
        UserType b = new UserType(id, "OutroNome");
        UserType c = new UserType(UUID.randomUUID(), "Cliente");

        assertThat(a).isEqualTo(b);
        assertThat(a).hasSameHashCodeAs(b);
        assertThat(a).isNotEqualTo(c);
        assertThat(a).isNotEqualTo(null);
        assertThat(a).isNotEqualTo("string");
        assertThat(a).isEqualTo(a);
    }

    @Test
    void setId_defineId() {
        UserType t = UserType.of("Cliente");
        UUID id = UUID.randomUUID();
        t.setId(id);
        assertThat(t.getId()).isEqualTo(id);
    }
}
