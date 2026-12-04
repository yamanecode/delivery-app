package com.deliverytech.delivery_api.controller;

import com.deliverytech.delivery_api.config.TestDataConfiguration;
import com.deliverytech.delivery_api.model.Client;
import com.deliverytech.delivery_api.repository.ClientRepository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@WithMockUser(roles = "ADMIN")
@Import(TestDataConfiguration.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
@DisplayName("ClientController Integration Tests")
class ClientControllerIT {

    // Keep this equal to ClientController's @RequestMapping.
    private static final String BASE_URL = "/clients";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ClientRepository clientRepository;

    // Client created by TestDataConfiguration before each test.
    private Client existingClient() {
        return clientRepository.findAll().get(0);
    }

    @Test
    @DisplayName("Should create the client successfully with valid data")
    void should_CreateClient_When_ValidData() throws Exception {
        // Given: payload in the ClientReqDTO format (not the JPA entity)
        Map<String, Object> payload = Map.of(
                "name", "Maria Silva",
                "email", "mary@email.com",
                "phone", "11999999999",
                "address", "123 Flower Street - Downtown"
        );

        // When & Then
        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.name", is("Maria Silva")))
                .andExpect(jsonPath("$.email", is("mary@email.com")))
                .andExpect(jsonPath("$.phone", is("11999999999")));
    }

    @Test
    @DisplayName("Should return 400 error when data is invalid")
    void should_ReturnBadRequest_When_InvalidData() throws Exception {
        // Given: empty name and email in an invalid format
        Map<String, Object> payload = Map.of(
                "name", "",
                "email", "invalid-email"
        );

        // When & Then: GlobalExceptionHandler returns the per-field errors in "details"
        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.name").exists())
                .andExpect(jsonPath("$.details.email").exists());
    }

    @Test
    @DisplayName("Should find client by existing ID")
    void should_ReturnClient_When_IdExists() throws Exception {
        // Given
        Client client = existingClient();

        // When & Then
        mockMvc.perform(get(BASE_URL + "/{id}", client.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(client.getId().intValue())))
                .andExpect(jsonPath("$.name", is(client.getName())))
                .andExpect(jsonPath("$.email", is(client.getEmail())));
    }

    @Test
    @DisplayName("Should return 404 when client does not exist")
    void should_ReturnNotFound_When_ClientNotExists() throws Exception {
        // When & Then
        mockMvc.perform(get(BASE_URL + "/{id}", 999_999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", containsString("Client not found")));
    }

    @Test
    @DisplayName("Should list active clients")
    void should_ReturnActiveClients_When_Listing() throws Exception {
        // When & Then: the endpoint returns a simple (non-paginated) list
        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThan(0))))
                .andExpect(jsonPath("$[0].email", is("client.test@gmail.com")));
    }

    @Test
    @DisplayName("Should update existing client")
    void should_UpdateClient_When_ClientExists() throws Exception {
        // Given
        Client client = existingClient();
        Map<String, Object> payload = Map.of(
                "name", "Updated Name",
                "email", client.getEmail(),
                "phone", "11777777777",
                "address", "Av. Paulista, 1000 - Bela Vista"
        );

        // When & Then
        mockMvc.perform(put(BASE_URL + "/{id}", client.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(client.getId().intValue())))
                .andExpect(jsonPath("$.name", is("Updated Name")))
                .andExpect(jsonPath("$.phone", is("11777777777")))
                .andExpect(jsonPath("$.address", is("Av. Paulista, 1000 - Bela Vista")));
    }

    @Test
    @DisplayName("Should deactivate active client (soft delete)")
    void should_DeactivateClient_When_ClientIsActive() throws Exception {
        // Given
        Client client = existingClient();

        // When & Then: PATCH toggles the status; the test client starts active
        mockMvc.perform(patch(BASE_URL + "/{id}/status", client.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active", is(false)));

        // And it no longer appears in the active listing
        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", not(hasItem(client.getId().intValue()))));
    }

}