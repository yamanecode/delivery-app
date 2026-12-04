package com.deliverytech.delivery_api.service;

import com.deliverytech.delivery_api.config.ModelMapperConfig;
import com.deliverytech.delivery_api.dto.req.OrderItemReqDTO;
import com.deliverytech.delivery_api.dto.req.OrderReqDTO;
import com.deliverytech.delivery_api.dto.res.OrderResDTO;
import com.deliverytech.delivery_api.enums.OrderStatus;
import com.deliverytech.delivery_api.exception.BusinessException;
import com.deliverytech.delivery_api.exception.EntityNotFoundException;
import com.deliverytech.delivery_api.model.Client;
import com.deliverytech.delivery_api.model.OrderItem;
import com.deliverytech.delivery_api.model.Order;
import com.deliverytech.delivery_api.model.Product;
import com.deliverytech.delivery_api.model.Restaurant;
import com.deliverytech.delivery_api.repository.ClientRepository;
import com.deliverytech.delivery_api.repository.OrderRepository;
import com.deliverytech.delivery_api.repository.ProductRepository;
import com.deliverytech.delivery_api.repository.RestaurantRepository;
import com.deliverytech.delivery_api.service.impl.OrderServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
@DisplayName("Order Service Tests")
public class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private RestaurantRepository restaurantRepository;

    @Mock
    private ProductRepository productRepository;

    // Real ModelMapper with the SAME configuration as production (STRICT),
    // to really validate the client.id -> clientId mapping, etc.
    @Spy
    private ModelMapper modelMapper = new ModelMapperConfig().modelMapper();

    @InjectMocks
    private OrderServiceImpl orderService;

    private Client client;
    private Restaurant restaurant;
    private Product product;

    @BeforeEach
    void setup() {
        client = new Client();
        client.setId(1L);
        client.setName("John Smith");
        client.setEmail("john@email.com");
        client.setActive(true);

        restaurant = new Restaurant();
        restaurant.setId(10L);
        restaurant.setName("Pizza Nona");
        restaurant.setDeliveryFee(new BigDecimal("5.00"));
        restaurant.setActive(true);

        product = new Product();
        product.setId(100L);
        product.setName("Pizza Margherita");
        product.setPrice(new BigDecimal("45.00"));
        product.setAvailable(true);
        product.setRestaurant(restaurant);
    }

    private OrderItemReqDTO createItemDto(Long productId, int quantity) {
        OrderItemReqDTO item = new OrderItemReqDTO();
        item.setProductId(productId);
        item.setQuantity(quantity);
        return item;
    }

    private OrderReqDTO createDto(int quantity) {
        OrderReqDTO dto = new OrderReqDTO();
        dto.setClientId(1L);
        dto.setRestaurantId(10L);
        dto.setDeliveryAddress("100 A Street");
        dto.setItems(List.of(createItemDto(100L, quantity)));
        return dto;
    }

    private Order createOrder(OrderStatus status) {
        Order order = new Order();
        order.setId(50L);
        order.setOrderNumber("PED-TEST");
        order.setClient(client);
        order.setRestaurant(restaurant);
        order.setOrderDate(LocalDateTime.now());
        order.setOrderStatus(status);
        return order;
    }

    // Common happy-path stubs for createOrder
    private void stubValidCreation() {
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(restaurantRepository.findById(10L)).thenReturn(Optional.of(restaurant));
        when(productRepository.findById(100L)).thenReturn(Optional.of(product));
    }

    // ---------- createOrder ----------

    @Test
    @DisplayName("Should create order with valid data, calculating subtotal and total")
    void should_CreateOrder_When_ValidData() {
        // Given
        stubValidCreation();
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> {
            Order p = inv.getArgument(0);
            p.setId(50L);
            return p;
        });

        // When
        OrderResDTO result = orderService.createOrder(createDto(2));

        // Then: 2 x 45.00 = 90.00 + fee 5.00 = 95.00
        assertNotNull(result);
        assertEquals(50L, result.getId());
        assertEquals(OrderStatus.PENDING, result.getOrderStatus());
        assertEquals(1L, result.getClientId());
        assertEquals(10L, result.getRestaurantId());
        assertNotNull(result.getOrderNumber());
        assertEquals(0, new BigDecimal("90.00").compareTo(result.getSubtotal()));
        assertEquals(0, new BigDecimal("5.00").compareTo(result.getDeliveryFee()));
        assertEquals(0, new BigDecimal("95.00").compareTo(result.getTotalValue()));

        // And the items were built and linked to the order
        ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository).save(captor.capture());
        Order saved = captor.getValue();
        assertEquals("100 A Street", saved.getDeliveryAddress());
        assertEquals(1, saved.getItems().size());

        OrderItem item = saved.getItems().get(0);
        assertSame(saved, item.getOrder());
        assertSame(product, item.getProduct());
        assertEquals(2, item.getQuantity());
        assertEquals(0, new BigDecimal("45.00").compareTo(item.getUnitPrice()));
        assertEquals(0, new BigDecimal("90.00").compareTo(item.getTotalPrice()));
    }

    @Test
    @DisplayName("Should throw an exception when the client does not exist")
    void should_ThrowException_When_ClientNotExists() {
        // Given
        when(clientRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(EntityNotFoundException.class,
            () -> orderService.createOrder(createDto(1)));
        verify(orderRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw an exception when the client is inactive")
    void should_ThrowException_When_ClientIsInactive() {
        // Given
        client.setActive(false);
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class,
            () -> orderService.createOrder(createDto(1)));

        assertEquals("Inactive client cannot place orders", exception.getMessage());
        verify(orderRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw an exception when the restaurant does not exist")
    void should_ThrowException_When_RestaurantNotExists() {
        // Given
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(restaurantRepository.findById(10L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(EntityNotFoundException.class,
            () -> orderService.createOrder(createDto(1)));
        verify(orderRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw an exception when the restaurant is inactive")
    void should_ThrowException_When_RestaurantIsInactive() {
        // Given
        restaurant.setActive(false);
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(restaurantRepository.findById(10L)).thenReturn(Optional.of(restaurant));

        // When & Then
        assertThrows(BusinessException.class,
            () -> orderService.createOrder(createDto(1)));
        verify(orderRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw an exception when the product does not exist")
    void should_ThrowException_When_ProductNotExists() {
        // Given
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(restaurantRepository.findById(10L)).thenReturn(Optional.of(restaurant));
        when(productRepository.findById(100L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(EntityNotFoundException.class,
            () -> orderService.createOrder(createDto(1)));
        verify(orderRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw an exception when the product is unavailable")
    void should_ThrowException_When_ProductIsUnavailable() {
        // Given
        product.setAvailable(false);
        stubValidCreation();

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class,
            () -> orderService.createOrder(createDto(1)));

        assertEquals("Product unavailable: Pizza Margherita", exception.getMessage());
        verify(orderRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw an exception when the product belongs to another restaurant")
    void should_ThrowException_When_ProductBelongsToAnotherRestaurant() {
        // Given
        Restaurant other = new Restaurant();
        other.setId(99L);
        product.setRestaurant(other);
        stubValidCreation();

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class,
            () -> orderService.createOrder(createDto(1)));

        assertEquals("Product does not belong to the selected restaurant", exception.getMessage());
        verify(orderRepository, never()).save(any());
    }

    // ---------- lookups ----------

    @Test
    @DisplayName("Should find order by existing ID")
    void should_ReturnOrder_When_IdExists() {
        // Given
        when(orderRepository.findById(50L)).thenReturn(Optional.of(createOrder(OrderStatus.PENDING)));

        // When
        OrderResDTO result = orderService.findOrderById(50L);

        // Then
        assertNotNull(result);
        assertEquals(50L, result.getId());
        assertEquals("PED-TEST", result.getOrderNumber());
        assertEquals(1L, result.getClientId());
        verify(orderRepository).findById(50L);
    }

    @Test
    @DisplayName("Should throw an exception when the order does not exist")
    void should_ThrowException_When_OrderNotExists() {
        // Given
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
            () -> orderService.findOrderById(999L));

        assertEquals("Order not found with ID: 999", exception.getMessage());
    }

    @Test
    @DisplayName("Should list a client's orders")
    void should_ReturnOrders_When_ListingByClient() {
        // Given
        when(orderRepository.findByClientIdWithItems(1L))
            .thenReturn(List.of(createOrder(OrderStatus.PENDING)));

        // When
        List<OrderResDTO> result = orderService.findOrdersByClient(1L);

        // Then
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getClientId());
        verify(orderRepository).findByClientIdWithItems(1L);
    }

    @Test
    @DisplayName("Should list the authenticated user's orders with pagination")
    void should_ReturnMyOrders_When_ClientExists() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        Page<Order> page = new PageImpl<>(List.of(createOrder(OrderStatus.PENDING)), pageable, 1);
        when(clientRepository.findByEmail("john@email.com")).thenReturn(Optional.of(client));
        when(orderRepository.findByClientIdOrderByOrderDateDesc(1L, pageable)).thenReturn(page);

        // When
        Page<OrderResDTO> result = orderService.listMyOrders("john@email.com", pageable);

        // Then
        assertEquals(1, result.getTotalElements());
        assertEquals(50L, result.getContent().get(0).getId());
    }

    @Test
    @DisplayName("Should throw an exception when listing my orders with no client linked to the email")
    void should_ThrowException_When_UserHasNoClient() {
        // Given
        when(clientRepository.findByEmail("no.client@email.com")).thenReturn(Optional.empty());

        // When & Then
        assertThrows(EntityNotFoundException.class,
            () -> orderService.listMyOrders("no.client@email.com", PageRequest.of(0, 10)));
        verify(orderRepository, never()).findByClientIdOrderByOrderDateDesc(any(), any());
    }

    // ---------- updateOrderStatus ----------

    @Test
    @DisplayName("Should update status on an allowed transition")
    void should_UpdateStatus_When_TransitionIsAllowed() {
        // Given
        Order order = createOrder(OrderStatus.PENDING);
        when(orderRepository.findById(50L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        // When
        OrderResDTO result = orderService.updateOrderStatus(50L, OrderStatus.CONFIRMED);

        // Then
        assertEquals(OrderStatus.CONFIRMED, result.getOrderStatus());
        verify(orderRepository).save(order);
    }

    @Test
    @DisplayName("Should reject an invalid status transition")
    void should_ThrowException_When_TransitionIsNotAllowed() {
        // Given: PENDING -> DELIVERED pula etapas
        when(orderRepository.findById(50L)).thenReturn(Optional.of(createOrder(OrderStatus.PENDING)));

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class,
            () -> orderService.updateOrderStatus(50L, OrderStatus.DELIVERED));

        assertEquals("Invalid status transition: PENDING -> DELIVERED", exception.getMessage());
        verify(orderRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw an exception when updating the status of a nonexistent order")
    void should_ThrowException_When_UpdatingStatusOfNonExistentOrder() {
        // Given
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(EntityNotFoundException.class,
            () -> orderService.updateOrderStatus(999L, OrderStatus.CONFIRMED));
        verify(orderRepository, never()).save(any());
    }

    // ---------- cancelOrder ----------

    @Test
    @DisplayName("Should cancel PENDING order")
    void should_CancelOrder_When_StatusIsPendente() {
        // Given
        Order order = createOrder(OrderStatus.PENDING);
        when(orderRepository.findById(50L)).thenReturn(Optional.of(order));

        // When
        orderService.cancelOrder(50L);

        // Then
        assertEquals(OrderStatus.CANCELLED, order.getOrderStatus());
        verify(orderRepository).save(order);
    }

    @Test
    @DisplayName("Should reject cancelling an order in PREPARING")
    void should_ThrowException_When_CancelNotAllowed() {
        // Given
        Order order = createOrder(OrderStatus.PREPARING);
        when(orderRepository.findById(50L)).thenReturn(Optional.of(order));

        // When & Then
        assertThrows(BusinessException.class, () -> orderService.cancelOrder(50L));
        assertEquals(OrderStatus.PREPARING, order.getOrderStatus());
        verify(orderRepository, never()).save(any());
    }

    // ---------- calculateOrderTotal ----------

    @Test
    @DisplayName("Should calculate the items total without the delivery fee")
    void should_CalculateTotal_When_ValidItems() {
        // Given
        Product other = new Product();
        other.setId(200L);
        other.setPrice(new BigDecimal("10.50"));
        when(productRepository.findById(100L)).thenReturn(Optional.of(product));
        when(productRepository.findById(200L)).thenReturn(Optional.of(other));

        // When: 2 x 45.00 + 3 x 10.50 = 121.50
        BigDecimal total = orderService.calculateOrderTotal(
            List.of(createItemDto(100L, 2), createItemDto(200L, 3)));

        // Then
        assertEquals(0, new BigDecimal("121.50").compareTo(total));
        verify(orderRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw an exception when calculating with a nonexistent product")
    void should_ThrowException_When_CalculatingWithNonExistentProduct() {
        // Given
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(EntityNotFoundException.class,
            () -> orderService.calculateOrderTotal(List.of(createItemDto(999L, 1))));
    }
}
