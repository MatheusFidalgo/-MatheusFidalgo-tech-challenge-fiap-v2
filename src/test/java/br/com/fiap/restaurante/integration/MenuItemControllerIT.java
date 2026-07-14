package br.com.fiap.restaurante.integration;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class MenuItemControllerIT extends AbstractIntegrationTest {

    private String setupRestaurant() throws Exception {
        String typeId = createUserType("Dono de Restaurante");
        String ownerId = createUser("Dono", "dono.menu@e.com", "dono.menu", typeId);
        return createRestaurant("Restaurante Teste", ownerId);
    }

    @Test
    void fluxoCompletoDeItemDeCardapio() throws Exception {
        String restId = setupRestaurant();

        String body = """
                {"restaurantId":"%s","name":"Lasanha","description":"Massa artesanal",
                 "price":49.90,"availableOnlyAtRestaurant":true,"photoPath":"/fotos/lasanha.jpg"}
                """.formatted(restId);
        String itemId = readJson(mockMvc.perform(post("/api/v1/menu-items")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Lasanha"))
                .andExpect(jsonPath("$.availableOnlyAtRestaurant").value(true))
                .andReturn()).get("id").asText();

        // findById
        mockMvc.perform(get("/api/v1/menu-items/{id}", itemId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(49.90));

        // list por restaurante
        mockMvc.perform(get("/api/v1/menu-items").param("restaurantId", restId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        // update
        String update = """
                {"name":"Nhoque","description":"Batata","price":39.90,
                 "availableOnlyAtRestaurant":false,"photoPath":"/fotos/nhoque.jpg"}
                """;
        mockMvc.perform(put("/api/v1/menu-items/{id}", itemId)
                        .contentType(MediaType.APPLICATION_JSON).content(update))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Nhoque"))
                .andExpect(jsonPath("$.availableOnlyAtRestaurant").value(false));

        // delete
        mockMvc.perform(delete("/api/v1/menu-items/{id}", itemId))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/v1/menu-items/{id}", itemId))
                .andExpect(status().isNotFound());
    }

    @Test
    void retorna404QuandoRestauranteNaoExiste() throws Exception {
        String body = """
                {"restaurantId":"00000000-0000-0000-0000-000000000000","name":"X",
                 "description":"Y","price":10.00,"availableOnlyAtRestaurant":false,"photoPath":null}
                """;
        mockMvc.perform(post("/api/v1/menu-items")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isNotFound());
    }

    @Test
    void retorna400ParaPrecoInvalido() throws Exception {
        String restId = setupRestaurant();
        String body = """
                {"restaurantId":"%s","name":"Item","description":"D",
                 "price":-5.00,"availableOnlyAtRestaurant":false,"photoPath":null}
                """.formatted(restId);
        mockMvc.perform(post("/api/v1/menu-items")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }
}
