package br.com.fiap.restaurante.integration;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class RestaurantControllerIT extends AbstractIntegrationTest {

    @Test
    void fluxoCompletoDeRestaurante() throws Exception {
        String typeId = createUserType("Dono de Restaurante");
        String ownerId = createUser("Dono", "dono@e.com", "dono.rest", typeId);

        String restId = createRestaurant("Cantina da Nona", ownerId);

        // findById
        mockMvc.perform(get("/api/v1/restaurants/{id}", restId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Cantina da Nona"))
                .andExpect(jsonPath("$.ownerId").value(ownerId))
                .andExpect(jsonPath("$.address.city").value("Sao Paulo"));

        // list por owner
        mockMvc.perform(get("/api/v1/restaurants").param("ownerId", ownerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        // list por nome
        mockMvc.perform(get("/api/v1/restaurants").param("name", "Cantina"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        // update
        String update = """
                {"name":"Trattoria","address":{"street":"R","number":"2","complement":null,
                 "city":"Rio","state":"RJ","zipCode":"20000-000"},
                 "cuisineType":"Mediterranea","openingHours":"12:00-00:00","ownerId":"%s"}
                """.formatted(ownerId);
        mockMvc.perform(put("/api/v1/restaurants/{id}", restId)
                        .contentType(MediaType.APPLICATION_JSON).content(update))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Trattoria"))
                .andExpect(jsonPath("$.cuisineType").value("Mediterranea"));

        // delete
        mockMvc.perform(delete("/api/v1/restaurants/{id}", restId))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/v1/restaurants/{id}", restId))
                .andExpect(status().isNotFound());
    }

    @Test
    void retorna404QuandoDonoNaoExiste() throws Exception {
        String body = """
                {"name":"Sem Dono","address":{"street":"R","number":"1","complement":null,
                 "city":"SP","state":"SP","zipCode":"01000-000"},
                 "cuisineType":"Japonesa","openingHours":"11-23h",
                 "ownerId":"00000000-0000-0000-0000-000000000000"}
                """;
        mockMvc.perform(post("/api/v1/restaurants")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isNotFound());
    }

    @Test
    void retorna400ParaCamposInvalidos() throws Exception {
        mockMvc.perform(post("/api/v1/restaurants")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\"}"))
                .andExpect(status().isBadRequest());
    }
}
