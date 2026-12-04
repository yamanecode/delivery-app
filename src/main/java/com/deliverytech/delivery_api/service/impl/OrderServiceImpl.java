package com.deliverytech.delivery_api.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
import com.deliverytech.delivery_api.service.OrderService;

/*
 * Exceptions:
 * - EntityNotFoundException (from our exception package, NOT jakarta.persistence) -> 404
 * - BusinessException (business rule violated) -> 400
 * GlobalExceptionHandler only knows these two; anything else becomes a 500.
 */
@Service
@Transactional
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public OrderResDTO createOrder(OrderReqDTO dto) {
        // 1. Validate the client exists and is active
        Client client = clientRepository.findById(dto.getClientId())
            .orElseThrow(() -> new EntityNotFoundException("Client", dto.getClientId()));

        if (!client.isActive()) {
            throw new BusinessException("Inactive client cannot place orders");
        }

        // 2. Validate the restaurant exists and is active
        Restaurant restaurant = restaurantRepository.findById(dto.getRestaurantId())
            .orElseThrow(() -> new EntityNotFoundException("Restaurant", dto.getRestaurantId()));

        if (!restaurant.isActive()) {
            throw new BusinessException("Restaurant is not available");
        }

        Order order = new Order();

        // 3. Validate products and build the items with the product's current price
        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;

        for (OrderItemReqDTO itemDTO : dto.getItems()) {
            Product product = productRepository.findById(itemDTO.getProductId())
                .orElseThrow(() -> new EntityNotFoundException("Product", itemDTO.getProductId()));

            if (!product.isAvailable()) {
                throw new BusinessException("Product unavailable: " + product.getName());
            }

            if (product.getRestaurant() == null
                    || !product.getRestaurant().getId().equals(restaurant.getId())) {
                throw new BusinessException("Product does not belong to the selected restaurant");
            }

            BigDecimal totalPrice = product.getPrice()
                .multiply(BigDecimal.valueOf(itemDTO.getQuantity()));

            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProduct(product);
            item.setQuantity(itemDTO.getQuantity());
            item.setUnitPrice(product.getPrice());
            item.setTotalPrice(totalPrice);
            orderItems.add(item);

            subtotal = subtotal.add(totalPrice);
        }

        // 4. Calculate the order total (a null fee is treated as zero)
        BigDecimal deliveryFee = restaurant.getDeliveryFee() != null
            ? restaurant.getDeliveryFee()
            : BigDecimal.ZERO;

        // 5. Save the order; items are persisted through the Order.items cascade
        order.setOrderNumber(generateOrderNumber());
        order.setClient(client);
        order.setRestaurant(restaurant);
        order.setOrderDate(LocalDateTime.now());
        order.setOrderStatus(OrderStatus.PENDING);
        order.setDeliveryAddress(dto.getDeliveryAddress());
        order.setItems(orderItems);
        order.setSubtotal(subtotal);
        order.setDeliveryFee(deliveryFee);
        order.setTotalValue(subtotal.add(deliveryFee));

        Order savedOrder = orderRepository.save(order);

        return modelMapper.map(savedOrder, OrderResDTO.class);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResDTO findOrderById(Long id) {
        return modelMapper.map(findOrder(id), OrderResDTO.class);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResDTO> findOrdersByClient(Long clientId) {
        // Filtered query in the database (previously findAll() + in-memory filter)
        return orderRepository.findByClientIdWithItems(clientId).stream()
            .map(order -> modelMapper.map(order, OrderResDTO.class))
            .toList();
    }

    @Override
    public OrderResDTO updateOrderStatus(Long id, OrderStatus newStatus) {
        Order order = findOrder(id);

        OrderStatus currentStatus = order.getOrderStatus();
        if (!isValidTransition(currentStatus, newStatus)) {
            throw new BusinessException("Invalid status transition: " + currentStatus + " -> " + newStatus);
        }

        order.setOrderStatus(newStatus);
        Order updatedOrder = orderRepository.save(order);

        return modelMapper.map(updatedOrder, OrderResDTO.class);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal calculateOrderTotal(List<OrderItemReqDTO> items) {
        BigDecimal total = BigDecimal.ZERO;

        for (OrderItemReqDTO item : items) {
            Product product = productRepository.findById(item.getProductId())
                .orElseThrow(() -> new EntityNotFoundException("Product", item.getProductId()));

            total = total.add(product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        }

        return total;
    }

    @Override
    public void cancelOrder(Long id) {
        Order order = findOrder(id);

        OrderStatus currentStatus = order.getOrderStatus();
        if (!canBeCancelled(currentStatus)) {
            throw new BusinessException("Order cannot be cancelled in status: " + currentStatus);
        }

        order.setOrderStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderResDTO> listByClient(Long clientId, Pageable pageable) {
        return orderRepository.findByClientIdOrderByOrderDateDesc(clientId, pageable)
            .map(p -> modelMapper.map(p, OrderResDTO.class));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderResDTO> listMyOrders(String userEmail, Pageable pageable) {
        Client client = clientRepository.findByEmail(userEmail)
            .orElseThrow(() -> new EntityNotFoundException("Client not found for the authenticated user"));
        return listByClient(client.getId(), pageable);
    }

    // ---------------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------------

    private Order findOrder(Long id) {
        return orderRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Order not found with ID: " + id));
    }

    // Readable and unique-enough number to identify the order (e.g. PED-1A2B3C4D)
    private String generateOrderNumber() {
        return "PED-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private boolean isValidTransition(OrderStatus currentStatus, OrderStatus newStatus) {
        if (currentStatus == null || newStatus == null) {
            return false;
        }
        return switch (currentStatus) {
            case PENDING -> newStatus == OrderStatus.CONFIRMED || newStatus == OrderStatus.CANCELLED;
            case CONFIRMED -> newStatus == OrderStatus.PREPARING || newStatus == OrderStatus.CANCELLED;
            case PREPARING -> newStatus == OrderStatus.OUT_FOR_DELIVERY;
            case OUT_FOR_DELIVERY -> newStatus == OrderStatus.DELIVERED;
            default -> false;
        };
    }

    private boolean canBeCancelled(OrderStatus status) {
        return status == OrderStatus.PENDING || status == OrderStatus.CONFIRMED;
    }
}
