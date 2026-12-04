package com.deliverytech.delivery_api.controller;


import com.deliverytech.delivery_api.dto.req.OrderItemReqDTO;
import com.deliverytech.delivery_api.dto.req.OrderReqDTO;
import com.deliverytech.delivery_api.dto.res.OrderResDTO;
import com.deliverytech.delivery_api.dto.req.OrderStatusReqDTO;
import com.deliverytech.delivery_api.model.Order;
import com.deliverytech.delivery_api.enums.OrderStatus;
import com.deliverytech.delivery_api.service.OrderService;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

// REST controller for Order
@RestController
@RequestMapping("/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    // injecting the Order service
    @Autowired
    private OrderService orderService;

    /*
    Create new order
    using the POST verb we create the order, linking
    a client and a restaurant through the request parameters (@RequestParam)
    */
    @PostMapping
    public ResponseEntity<OrderResDTO> createOrder(@Valid @RequestBody OrderReqDTO dto) {
        OrderResDTO order = orderService.createOrder(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }

    /*
    Find order by ID
    */
    @GetMapping("/{id}")
    public ResponseEntity<OrderResDTO> findById(@PathVariable Long id) {
        OrderResDTO order = orderService.findOrderById(id);
        return ResponseEntity.ok(order);
    }

    /*
    List orders by client
    returns the order history of a specific client,
    sorted (in the repository) from newest to oldest
    */
    @GetMapping("/client/{clientId}")
    public ResponseEntity<List<OrderResDTO>> findByClient(@PathVariable Long clientId) {
        List<OrderResDTO> orders = orderService.findOrdersByClient(clientId);
        return ResponseEntity.ok(orders);
    }

    /*
    Update order status
    using the PUT verb we change the order status
    (e.g. PENDING -> CONFIRMED -> PREPARING -> OUT_FOR_DELIVERY -> DELIVERED)
    */
    @PatchMapping("/{id}/status")
    public ResponseEntity<OrderResDTO> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody OrderStatusReqDTO statusDTO) {
        OrderResDTO order = orderService.updateOrderStatus(id, statusDTO.getStatus());
        return ResponseEntity.ok(order);
    }

    /*
    Cancel order
    using the PUT verb we change the order status to CANCELLED,
    with an optional reason given as a request parameter
    */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelOrder(@PathVariable Long id) {
        orderService.cancelOrder(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/calculate")
    public ResponseEntity<BigDecimal> calculateTotal(@Valid @RequestBody List<OrderItemReqDTO> items) {
        BigDecimal total = orderService.calculateOrderTotal(items);
        return ResponseEntity.ok(total);
    }

}