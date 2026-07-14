package br.com.fiap.restaurante.domain.model;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class UserTest {

    private Address address() {
        return new Address("Rua A", "10", "ap 1", "Sao Paulo", "SP", "01000-000");
    }

    @Test
    void create_preencheCamposEData() {
        UserType type = new UserType(UUID.randomUUID(), "Cliente");
        User u = User.create("Maria", "m@e.com", "maria", "hash", address(), type);

        assertThat(u.getId()).isNull();
        assertThat(u.getName()).isEqualTo("Maria");
        assertThat(u.getEmail()).isEqualTo("m@e.com");
        assertThat(u.getLogin()).isEqualTo("maria");
        assertThat(u.getPassword()).isEqualTo("hash");
        assertThat(u.getType()).isEqualTo(type);
        assertThat(u.getAddress()).isEqualTo(address());
        assertThat(u.getLastUpdatedAt()).isNotNull();
    }

    @Test
    void updateInfo_atualizaDadosMantendoSenha() {
        User u = User.create("Maria", "m@e.com", "maria", "hash", address(),
                new UserType(UUID.randomUUID(), "Cliente"));
        Address novo = new Address("Rua B", "20", null, "Rio", "RJ", "20000-000");
        u.updateInfo("Maria Souza", "ms@e.com", "msouza", novo);

        assertThat(u.getName()).isEqualTo("Maria Souza");
        assertThat(u.getEmail()).isEqualTo("ms@e.com");
        assertThat(u.getLogin()).isEqualTo("msouza");
        assertThat(u.getAddress()).isEqualTo(novo);
        assertThat(u.getPassword()).isEqualTo("hash");
    }

    @Test
    void assignType_trocaTipo() {
        User u = User.create("Maria", "m@e.com", "maria", "hash", address(),
                new UserType(UUID.randomUUID(), "Cliente"));
        UserType novo = new UserType(UUID.randomUUID(), "Dono de Restaurante");
        u.assignType(novo);
        assertThat(u.getType()).isEqualTo(novo);
    }

    @Test
    void changePassword_trocaHash() {
        User u = User.create("Maria", "m@e.com", "maria", "hash", address(),
                new UserType(UUID.randomUUID(), "Cliente"));
        u.changePassword("novoHash");
        assertThat(u.getPassword()).isEqualTo("novoHash");
    }

    @Test
    void setId_defineId() {
        User u = User.create("Maria", "m@e.com", "maria", "hash", address(),
                new UserType(UUID.randomUUID(), "Cliente"));
        UUID id = UUID.randomUUID();
        u.setId(id);
        assertThat(u.getId()).isEqualTo(id);
    }
}
