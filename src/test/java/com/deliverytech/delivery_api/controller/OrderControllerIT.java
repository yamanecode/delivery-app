package com.deliverytech.delivery_api.controller;

import com.deliverytech.delivery_api.config.TestDataConfiguration;
import com.deliverytech.delivery_api.model.Client;
import com.deliverytech.delivery_api.model.Product;
import com.deliverytech.delivery_api.model.Restaurant;
import com.deliverytech.delivery_api.repository.ClientRepository;
import com.deliverytech.delivery_api.repository.ProductRepository;
import com.deliverytech.delivery_api.repository.RestaurantRepository;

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
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@WithMockUser(roles = "ADMIN")
@Import(TestDataConfiguration.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
@DisplayName("OrderController Integration Tests")
class OrderControllerIT {

    // Keep this equal to OrderController's @RequestMapping.
    private static final String BASE_URL = "/orders";

    // Must be the same value authentication.getName() returns for the test client.
    private static final String EMAIL_CLIENT = "client.test@gmail.com";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private ProductRepository productRepository;

    // ---------------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------------

    // Data created by TestDataConfiguration before each test.
    private Client existingClient() {
        return clientRepository.findAll().get(0);
    }

    private Restaurant existingRestaurant() {
        return restaurantRepository.findAll().get(0);
    }

    // TestDataConfiguration creates the product linked to the restaurant above.
    private Product existingProduct() {
        return productRepository.findAll().get(0);
    }

    // Overrides the class-level @WithMockUser(ADMIN) for this request only.
    private RequestPostProcessor comoClient() {
        return user(EMAIL_CLIENT).roles("CLIENT");
    }

    // Payload in the OrderReqDTO format (not the JPA entity)
    private Map<String, Object> validOrderPayload(int quantity) {
        return Map.of(
                "clientId", existingClient().getId(),
                "restaurantId", existingRestaurant().getId(),
                "deliveryAddress", "123 Flower Street - Downtown",
                "items", List.of(Map.of(
                        "productId", existingProduct().getId(),
                        "quantity", quantity
                ))
        );
    }

    // Creates an order via the API (as CLIENT) and returns the generated ID.
    private Long createOrderViaApi() throws Exception {
        MvcResult result = mockMvc.perform(post(BASE_URL)
                        .with(comoClient())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validOrderPayload(2))))
                .andExpect(status().isCreated())
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString())
                .get("id").asLong();
    }

    private void updateStatusViaApi(Long id, String newStatus) throws Exception {
        mockMvc.perform(patch(BASE_URL + "/{id}/status", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("status", newStatus))))
                .andExpect(status().isOk());
    }

    // ---------------------------------------------------------------------
    // POST /orders
    // ---------------------------------------------------------------------

    @Test
    @DisplayName("Should create the order successfully with valid data")
    void should_CreateOrder_When_ValidData() throws Exception {
        // Given
        Client client = existingClient();
        Restaurant restaurant = existingRestaurant();

        // When & Then
        mockMvc.perform(post(BASE_URL)
                        .with(comoClient())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validOrderPayload(2))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.orderNumber", notNullValue()))
                .andExpect(jsonPath("$.orderStatus", is("PENDING")))
                .andExpect(jsonPath("$.clientId", is(client.getId().intValue())))
                .andExpect(jsonPath("$.restaurantId", is(restaurant.getId().intValue())))
                .andExpect(jsonPath("$.subtotal", notNullValue()))
                .andExpect(jsonPath("$.totalValue", notNullValue()));
    }

    @Test
    @DisplayName("Should return 400 error when order data is invalid")
    void should_ReturnBadRequest_When_InvalidOrderData() throws Exception {
        // Given: no client, no restaurant, empty address and empty item list
        Map<String, Object> payload = Map.of(
                "deliveryAddress", "",
                "items", List.of()
        );

        // When & Then: GlobalExceptionHandler returns the per-field errors in "details"
        mockMvc.perform(post(BASE_URL)
                        .with(comoClient())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.clientId").exists())
                .andExpect(jsonPath("$.details.restaurantId").exists())
                .andExpect(jsonPath("$.details.deliveryAddress").exists())
                .andExpect(jsonPath("$.details.items").exists());
    }

    @Test
    @DisplayName("Should return 403 when a user without the CLIENT role tries to create an order")
    void should_ReturnForbidden_When_CreatingOrderWithoutClientRole() throws Exception {
        // When & Then: the class runs as ADMIN, which is not in the POST's @PreAuthorize
        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validOrderPayload(1))))
                .andExpect(status().isForbidden());
    }

    // ---------------------------------------------------------------------
    // GET /orders/{id}
    // ---------------------------------------------------------------------

    @Test
    @DisplayName("Should find order by existing ID")
    void should_ReturnOrder_When_IdExists() throws Exception {
        // Given
        Long orderId = createOrderViaApi();

        // When & Then
        mockMvc.perform(get(BASE_URL + "/{id}", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(orderId.intValue())))
                .andExpect(jsonPath("$.clientId", is(existingClient().getId().intValue())))
                .andExpect(jsonPath("$.orderStatus", is("PENDING")));
    }

    @Test
    @DisplayName("Should return 404 when order does not exist")
    void should_ReturnNotFound_When_OrderNotExists() throws Exception {
        // When & Then
        mockMvc.perform(get(BASE_URL + "/{id}", 999_999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", containsString("Order not found")));
    }

    // ---------------------------------------------------------------------
    // GET /orders/client/{clientId} and GET /orders/my
    // ---------------------------------------------------------------------

    @Test
    @DisplayName("Should list a client's orders")
    void should_ReturnOrders_When_ListingByClient() throws Exception {
        // Given
        Long orderId = createOrderViaApi();
        Long clientId = existingClient().getId();

        // When & Then: the endpoint returns a simple (non-paginated) list
        mockMvc.perform(get(BASE_URL + "/client/{clientId}", clientId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThan(0))))
                .andExpect(jsonPath("$[*].id", hasItem(orderId.intValue())))
                .andExpect(jsonPath("$[*].clientId", everyItem(is(clientId.intValue()))));
    }

    @Test
    @DisplayName("Should list the authenticated client's orders with pagination")
    void should_ReturnMyOrders_When_ClientAuthenticated() throws Exception {
        // Given
        Long orderId = createOrderViaApi();

        // When & Then: the result is a Page, so the data is in "content"
        mockMvc.perform(get(BASE_URL + "/my")
                        .with(comoClient())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(greaterThan(0))))
                .andExpect(jsonPath("$.content[*].id", hasItem(orderId.intValue())));
    }

    // ---------------------------------------------------------------------
    // PATCH /orders/{id}/status
    // ---------------------------------------------------------------------

    @Test
    @DisplayName("Should update order status on an allowed transition")
    void should_UpdateStatus_When_TransitionIsAllowed() throws Exception {
        // Given
        Long orderId = createOrderViaApi();

        // When & Then: PENDING -> CONFIRMED (the class runs as ADMIN)
        mockMvc.perform(patch(BASE_URL + "/{id}/status", orderId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("status", "CONFIRMED"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(orderId.intValue())))
                .andExpect(jsonPath("$.orderStatus", is("CONFIRMED")));
    }

    @Test
    @DisplayName("Should reject an invalid status transition")
    void should_ReturnBadRequest_When_TransitionIsNotAllowed() throws Exception {
        // Given
        Long orderId = createOrderViaApi();

        // When & Then: PENDING -> DELIVERED pula etapas.
        // BusinessException -> 400 in GlobalExceptionHandler.
        mockMvc.perform(patch(BASE_URL + "/{id}/status", orderId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("status", "DELIVERED"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 403 when CLIENT tries to update status")
    void should_ReturnForbidden_When_ClientUpdatesStatus() throws Exception {
        // Given
        Long orderId = createOrderViaApi();

        // When & Then
        mockMvc.perform(patch(BASE_URL + "/{id}/status", orderId)
                        .with(comoClient())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("status", "CONFIRMED"))))
                .andExpect(status().isForbidden());
    }

    // ---------------------------------------------------------------------
    // DELETE /orders/{id}
    // ---------------------------------------------------------------------

    @Test
    @DisplayName("Should cancel PENDING order (soft delete)")
    void should_CancelOrder_When_StatusIsPendente() throws Exception {
        // Given
        Long orderId = createOrderViaApi();

        // When
        mockMvc.perform(delete(BASE_URL + "/{id}", orderId))
                .andExpect(status().isNoContent());

        // Then: the order still exists, but as CANCELLED
        mockMvc.perform(get(BASE_URL + "/{id}", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderStatus", is("CANCELLED")));
    }

    @Test
    @DisplayName("Should reject cancelling an order outside PENDING/CONFIRMED")
    void should_RejectCancel_When_StatusDoesNotAllow() throws Exception {
        // Given: PENDING -> CONFIRMED -> PREPARING
        Long orderId = createOrderViaApi();
        updateStatusViaApi(orderId, "CONFIRMED");
        updateStatusViaApi(orderId, "PREPARING");

        // When & Then: BusinessException -> 400
        mockMvc.perform(delete(BASE_URL + "/{id}", orderId))
                .andExpect(status().isBadRequest());
    }

    // ---------------------------------------------------------------------
    // POST /orders/calculate
    // ---------------------------------------------------------------------

    @Test
    @DisplayName("Should calculate the items total without creating an order")
    void should_CalculateTotal_When_ValidItems() throws Exception {
        // Given
        Product product = existingProduct();
        int quantity = 3;
        List<Map<String, Object>> items = List.of(Map.of(
                "productId", product.getId(),
                "quantity", quantity
        ));
        BigDecimal expected = product.getPrice().multiply(BigDecimal.valueOf(quantity));
        long ordersBefore = mockMvcCountOrdersOfClient();

        // When
        MvcResult result = mockMvc.perform(post(BASE_URL + "/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(items)))
                .andExpect(status().isOk())
                .andReturn();

        // Then: compareTo ignores scale differences (e.g. 30 vs 30.00)
        BigDecimal total = new BigDecimal(result.getResponse().getContentAsString());
        assertThat(total).isEqualByComparingTo(expected);

        // And no order was persisted
        assertThat(mockMvcCountOrdersOfClient()).isEqualTo(ordersBefore);
    }

    @Test
    @DisplayName("Should return 400 when calculating with an invalid item")
    void should_ReturnBadRequest_When_CalculatingWithInvalidItem() throws Exception {
        // Given: zero quantity (assumes OrderItemReqDTO has @Positive/@Min(1))
        List<Map<String, Object>> items = List.of(Map.of(
                "productId", existingProduct().getId(),
                "quantity", 0
        ));

        // When & Then
        mockMvc.perform(post(BASE_URL + "/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(items)))
                .andExpect(status().isBadRequest());
    }

    private long mockMvcCountOrdersOfClient() throws Exception {
        MvcResult result = mockMvc.perform(get(BASE_URL + "/client/{clientId}", existingClient().getId()))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).size();
    }

}