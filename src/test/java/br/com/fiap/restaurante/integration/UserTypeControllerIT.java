package br.com.fiap.restaurante.integration;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class UserTypeControllerIT extends AbstractIntegrationTest {

    @Test
    void crudCompletoDeTipoDeUsuario() throws Exception {
        // create
        MvcResult created = mockMvc.perform(post("/api/v1/user-types")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Gerente\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Gerente"))
                .andReturn();
        String id = readJson(created).get("id").asText();

        // findById
        mockMvc.perform(get("/api/v1/user-types/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Gerente"));

        // list
        mockMvc.perform(get("/api/v1/user-types"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(greaterThanOrEqualTo(1)));

        // update
        mockMvc.perform(put("/api/v1/user-types/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Supervisor\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Supervisor"));

        // delete
        mockMvc.perform(delete("/api/v1/user-types/{id}", id))
                .andExpect(status().isNoContent());

        // notFound depois de excluir
        mockMvc.perform(get("/api/v1/user-types/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void retorna409ParaNomeDuplicado() throws Exception {
        mockMvc.perform(post("/api/v1/user-types")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Atendente\"}"))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/v1/user-types")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Atendente\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void retorna400ParaNomeInvalido() throws Exception {
        mockMvc.perform(post("/api/v1/user-types")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\"}"))
                .andExpect(status().isBadRequest());
    }
}
