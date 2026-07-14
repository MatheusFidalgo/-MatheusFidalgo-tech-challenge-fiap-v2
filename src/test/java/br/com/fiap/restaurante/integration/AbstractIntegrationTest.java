package br.com.fiap.restaurante.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Base para os testes de integracao. Sobe o contexto completo com banco H2
 * (profile "test") e expoe utilitarios para criar dados via API.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
abstract class AbstractIntegrationTest {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    protected JsonNode readJson(MvcResult result) throws Exception {
        return objectMapper.readTree(result.getResponse().getContentAsString());
    }

    /** Cria um tipo de usuario e retorna seu id. */
    protected String createUserType(String name) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/user-types")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + name + "\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        return readJson(res).get("id").asText();
    }

    /** Cria um usuario com o tipo informado e retorna seu id. */
    protected String createUser(String name, String email, String login, String typeId) throws Exception {
        String body = """
                {
                  "name": "%s",
                  "email": "%s",
                  "login": "%s",
                  "password": "senhaSegura123",
                  "userTypeId": "%s",
                  "address": {
                    "street": "Av. Paulista", "number": "1000", "complement": "cj 1",
                    "city": "Sao Paulo", "state": "SP", "zipCode": "01310-000"
                  }
                }
                """.formatted(name, email, login, typeId);
        MvcResult res = mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
        return readJson(res).get("id").asText();
    }

    /** Cria um restaurante para o dono informado e retorna seu id. */
    protected String createRestaurant(String name, String ownerId) throws Exception {
        String body = """
                {
                  "name": "%s",
                  "address": {
                    "street": "Rua Boa", "number": "12", "complement": null,
                    "city": "Sao Paulo", "state": "SP", "zipCode": "01000-000"
                  },
                  "cuisineType": "Italiana",
                  "openingHours": "Seg-Sex 11:00-23:00",
                  "ownerId": "%s"
                }
                """.formatted(name, ownerId);
        MvcResult res = mockMvc.perform(post("/api/v1/restaurants")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
        return readJson(res).get("id").asText();
    }
}
