package com.deliverytech.delivery_api.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.deliverytech.delivery_api.dto.req.OrderItemReqDTO;
import com.deliverytech.delivery_api.dto.req.OrderReqDTO;
import com.deliverytech.delivery_api.dto.res.OrderResDTO;
import com.deliverytech.delivery_api.enums.OrderStatus;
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

import jakarta.persistence.EntityNotFoundException;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.lang.reflect.Method;

@Service
@Transactional 
public class OrderServiceImpl implements OrderService  {
    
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
    @Transactional
    public OrderResDTO createOrder(OrderReqDTO dto) {
        // 1. Validate the client exists and is active
        Client client = clientRepository.findById(dto.getClientId())
        /*
        .orElseThrow: if it is not found, it throws an exception
        using EntityNotFoundException
        with the message "Client not found"
        */
            .orElseThrow(() -> new EntityNotFoundException("Client not found"));

        /*
        If it is found, our if condition checks it after orElseThrow:
        if this client is not active, it throws an exception with a message
        (!client means it is not active)
        */
        if (!client.isActive()) {
            throw new IllegalArgumentException("Inactive client cannot place orders");
        }

        // 2. Validate the restaurant exists and is active
        Restaurant restaurant = restaurantRepository.findById(dto.getRestaurantId())
            .orElseThrow(() -> new EntityNotFoundException("Restaurant not found"));

        if (!restaurant.isActive()) {
            throw new IllegalArgumentException("Restaurant is not available");
        }

        // 3. Validate that all products exist and are available
        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;

        for (OrderItemReqDTO itemDTO : dto.getItems()) {
            Product product = productRepository.findById(itemDTO.getProductId())
                .orElseThrow(() -> new EntityNotFoundException("Product not found: " + itemDTO.getProductId()));

            if (!product.isAvailable()) {
                throw new IllegalArgumentException("Product unavailable: " + product.getName());
            }

            if (!product.getRestaurant().getId().equals(dto.getRestaurantId())) {
                throw new IllegalArgumentException("Product does not belong to the selected restaurant");
            }
        
    }

        // 4. Calculate the order total
        BigDecimal deliveryFee = restaurant.getDeliveryFee();
        BigDecimal totalValue = subtotal.add(deliveryFee);

        // 5. Save order
        Order order = new Order();
        order.setClient(client);
        order.setRestaurant(restaurant);
        order.setOrderDate(LocalDateTime.now());
        setOrderStatus(order, OrderStatus.PENDING);
        setProperty(order, "DeliveryAddress", dto.getDeliveryAddress());
        order.setSubtotal(subtotal);
        order.setDeliveryFee(deliveryFee);
        order.setTotalValue(totalValue);

        Order savedOrder = orderRepository.save(order);

        // 6. Save the order items
        for (OrderItem item : orderItems) {
            item.setOrder(savedOrder);
        }
        savedOrder.setItems(orderItems);

        // 7. Update stock (if applicable) - Simulation
        // In a real scenario, the stock would be decremented here

        // 8. Return the created order
        return modelMapper.map(savedOrder, OrderResDTO.class);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResDTO findOrderById(Long id) {
        Order order = orderRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Order not found with ID: " + id));

        return modelMapper.map(order, OrderResDTO.class);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResDTO> findOrdersByClient(Long clientId) {
        List<Order> orders = orderRepository.findAll().stream()
            .filter(order -> order.getClient() != null
                && clientId.equals(order.getClient().getId()))
            .collect(Collectors.toList());

        return orders.stream()
            .map(order -> modelMapper.map(order, OrderResDTO.class))
            .collect(Collectors.toList());
    }

    @Override
    public OrderResDTO updateOrderStatus(Long id, OrderStatus newStatus) {
        Order order = orderRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Order not found"));

        // Validate allowed status transitions
        OrderStatus currentStatus = getOrderStatus(order);
        if (!isValidTransition(currentStatus, newStatus)) {
            throw new IllegalArgumentException("Invalid status transition: " +
            currentStatus + " -> " + newStatus);
        }

        setOrderStatus(order, newStatus);
        Order updatedOrder = orderRepository.save(order);

        return modelMapper.map(updatedOrder, OrderResDTO.class);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal calculateOrderTotal(List<OrderItemReqDTO> items) {
        BigDecimal total = BigDecimal.ZERO;

        for (OrderItemReqDTO item : items) {
            Product product = productRepository.findById(item.getProductId())
                .orElseThrow(() -> new EntityNotFoundException("Product not found"));

            BigDecimal subtotalItem = product.getPrice()
                .multiply(BigDecimal.valueOf(item.getQuantity()));
            total = total.add(subtotalItem);
        }

        return total;
    }

    @Override
    public void cancelOrder(Long id) {
        Order order = orderRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Order not found"));

        OrderStatus currentStatus = getOrderStatus(order);
        if (!canBeCancelled(currentStatus)) {
            throw new IllegalArgumentException("Order cannot be cancelled in status: " + currentStatus);
        }

        setOrderStatus(order, OrderStatus.CANCELLED);
        orderRepository.save(order);
    }

    private OrderStatus getOrderStatus(Order order) {
        Object status = getProperty(order, "Status");
        return status instanceof OrderStatus ? (OrderStatus) status : null;
    }

    private void setOrderStatus(Order order, OrderStatus status) {
        setProperty(order, "Status", status);
    }

    private Object getProperty(Object target, String property) {
        try {
            Method method = target.getClass().getMethod("get" + property);
            return method.invoke(target);
        } catch (ReflectiveOperationException e) {
            throw new IllegalArgumentException("Property not found: " + property);
        }
    }

    private void setProperty(Object target, String property, Object value) {
        try {
            for (Method method : target.getClass().getMethods()) {
                if (method.getName().equals("set" + property) && method.getParameterCount() == 1) {
                    method.invoke(target, value);
                    return;
                }
            }
            throw new NoSuchMethodException(property);
        } catch (ReflectiveOperationException e) {
            throw new IllegalArgumentException("Property not found: " + property);
        }
    }

    private boolean isValidTransition(OrderStatus currentStatus, OrderStatus newStatus) {
        // Valid transition logic
        switch (currentStatus) {
            case PENDING:
                return newStatus == OrderStatus.CONFIRMED || newStatus == OrderStatus.CANCELLED;
            case CONFIRMED:
                return newStatus == OrderStatus.PREPARING || newStatus == OrderStatus.CANCELLED;
            case PREPARING:
                return newStatus == OrderStatus.OUT_FOR_DELIVERY;
            case OUT_FOR_DELIVERY:
                return newStatus == OrderStatus.DELIVERED;
            default:
                return false;
        }
    }

    private boolean canBeCancelled(OrderStatus status) {
        return status == OrderStatus.PENDING || status == OrderStatus.CONFIRMED;
    }

}

