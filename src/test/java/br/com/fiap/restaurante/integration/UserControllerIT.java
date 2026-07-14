package br.com.fiap.restaurante.integration;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class UserControllerIT extends AbstractIntegrationTest {

    @Test
    void fluxoCompletoDeUsuario() throws Exception {
        String typeId = createUserType("Cliente");
        String otherType = createUserType("Dono de Restaurante");
        String userId = createUser("Maria", "maria@e.com", "maria.silva", typeId);

        // findById
        mockMvc.perform(get("/api/v1/users/{id}", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type.name").value("Cliente"))
                .andExpect(jsonPath("$.password").doesNotExist());

        // update
        String update = """
                {"name":"Maria Souza","email":"maria2@e.com","login":"maria.souza",
                 "address":{"street":"R","number":"1","complement":null,"city":"SP","state":"SP","zipCode":"01000-000"}}
                """;
        mockMvc.perform(put("/api/v1/users/{id}", userId)
                        .contentType(MediaType.APPLICATION_JSON).content(update))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Maria Souza"));

        // associa novo tipo
        mockMvc.perform(put("/api/v1/users/{id}/type/{typeId}", userId, otherType))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type.name").value("Dono de Restaurante"));

        // troca senha
        mockMvc.perform(patch("/api/v1/users/{id}/password", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"senhaSegura123\",\"newPassword\":\"novaSenha456\"}"))
                .andExpect(status().isNoContent());

        // login valido com a nova senha
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\":\"maria.souza\",\"password\":\"novaSenha456\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authenticated").value(true));

        // login invalido
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\":\"maria.souza\",\"password\":\"errada\"}"))
                .andExpect(status().isUnauthorized());

        // delete
        mockMvc.perform(delete("/api/v1/users/{id}", userId))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/v1/users/{id}", userId))
                .andExpect(status().isNotFound());
    }

    @Test
    void retorna404ParaTipoInexistenteNoCadastro() throws Exception {
        String body = """
                {"name":"Joao","email":"joao@e.com","login":"joao","password":"senha123",
                 "userTypeId":"00000000-0000-0000-0000-000000000000",
                 "address":{"street":"R","number":"1","complement":null,"city":"SP","state":"SP","zipCode":"01000-000"}}
                """;
        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isNotFound());
    }

    @Test
    void retorna409ParaEmailDuplicado() throws Exception {
        String typeId = createUserType("ClienteDup");
        createUser("Ana", "ana@e.com", "ana.login", typeId);
        String body = """
                {"name":"Ana2","email":"ana@e.com","login":"ana.login2","password":"senha123",
                 "userTypeId":"%s",
                 "address":{"street":"R","number":"1","complement":null,"city":"SP","state":"SP","zipCode":"01000-000"}}
                """.formatted(typeId);
        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());
    }
}
