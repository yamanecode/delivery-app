package com.deliverytech.delivery_api.controller;

import com.deliverytech.delivery_api.dto.req.OrderItemReqDTO;
import com.deliverytech.delivery_api.dto.req.OrderReqDTO;
import com.deliverytech.delivery_api.dto.req.OrderStatusReqDTO;
import com.deliverytech.delivery_api.dto.res.OrderResDTO;
import com.deliverytech.delivery_api.service.OrderService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

// REST controller for Order
@RestController
@RequestMapping("/orders")
@CrossOrigin(origins = "*")
@Tag(name = "Orders", description = "Order management operations")
public class OrderController {

    // injecting the Order service
    @Autowired
    private OrderService orderService;

    /*
    List my orders
    using the GET verb we list the authenticated client's orders,
    paginated, sorted from newest to oldest
    */
    @GetMapping("/my")
    @PreAuthorize("hasRole('CLIENT')")
    @Operation(
        summary = "List my orders",
        description = "Returns the authenticated client's orders",
        security = @SecurityRequirement(name = "Bearer Authentication"),
        tags = {"Orders"}
    )
    public ResponseEntity<Page<OrderResDTO>> listMyOrders(
            @Parameter(hidden = true) Authentication authentication,
            @Parameter(description = "Pagination information") Pageable pageable) {

        Page<OrderResDTO> orders = orderService.listMyOrders(authentication.getName(), pageable);
        return ResponseEntity.ok(orders);
    }

    /*
    Create new order
    using the POST verb we create the order, linking
    a client and a restaurant through the request body (@RequestBody)
    */
    @PostMapping
    @PreAuthorize("hasRole('CLIENT')")
    @Operation(
        summary = "Create new order",
        description = "Creates a new order for the authenticated client",
        security = @SecurityRequirement(name = "Bearer Authentication"),
        tags = {"Orders"}
    )
    public ResponseEntity<OrderResDTO> createOrder(@Valid @RequestBody OrderReqDTO dto) {
        OrderResDTO order = orderService.createOrder(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }

    /*
    Find order by ID
    using the GET verb we return the details of a specific order
    */
    @GetMapping("/{id}")
    @Operation(
        summary = "Find order by ID",
        description = "Returns the details of a specific order by its ID",
        security = @SecurityRequirement(name = "Bearer Authentication"),
        tags = {"Orders"}
    )
    public ResponseEntity<OrderResDTO> findById(
            @Parameter(description = "Order ID", example = "1") @PathVariable Long id) {
        OrderResDTO order = orderService.findOrderById(id);
        return ResponseEntity.ok(order);
    }

    /*
    List orders by client
    returns the order history of a specific client,
    sorted from newest to oldest
    */
    @GetMapping("/client/{clientId}")
    @Operation(
        summary = "List orders by client",
        description = "Returns the order history of a specific client, from newest to oldest",
        security = @SecurityRequirement(name = "Bearer Authentication"),
        tags = {"Orders"}
    )
    public ResponseEntity<List<OrderResDTO>> findByClient(
            @Parameter(description = "Client ID", example = "1") @PathVariable Long clientId) {
        List<OrderResDTO> orders = orderService.findOrdersByClient(clientId);
        return ResponseEntity.ok(orders);
    }

    /*
    Update order status
    using the PATCH verb we change only the order status
    (e.g. PENDING -> CONFIRMED -> PREPARING -> OUT_FOR_DELIVERY -> DELIVERED)
    */
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('RESTAURANT') or hasRole('ADMIN')")
    @Operation(
        summary = "Update order status",
        description = "Updates an order's status, respecting the allowed transitions",
        security = @SecurityRequirement(name = "Bearer Authentication"),
        tags = {"Orders"}
    )
    public ResponseEntity<OrderResDTO> updateStatus(
            @Parameter(description = "Order ID", example = "1") @PathVariable Long id,
            @Valid @RequestBody OrderStatusReqDTO statusDTO) {
        OrderResDTO order = orderService.updateOrderStatus(id, statusDTO.getStatus());
        return ResponseEntity.ok(order);
    }

    /*
    Cancel order
    using the DELETE verb we change the order status to CANCELLED
    (the record is not removed from the database); only allowed in PENDING and CONFIRMED status
    */
    @DeleteMapping("/{id}")
    @Operation(
        summary = "Cancel order",
        description = "Cancels an order in PENDING or CONFIRMED status. The order is not deleted, only marked as CANCELLED",
        security = @SecurityRequirement(name = "Bearer Authentication"),
        tags = {"Orders"}
    )
    public ResponseEntity<Void> cancelOrder(
            @Parameter(description = "Order ID", example = "1") @PathVariable Long id) {
        orderService.cancelOrder(id);
        return ResponseEntity.noContent().build();
    }

    /*
    Calculate order total
    using the POST verb we simulate the value of the items before creating the order,
    without persisting anything (does not include the delivery fee)
    */
    @PostMapping("/calculate")
    @Operation(
        summary = "Calculate order total",
        description = "Simulates the total value of the given items without creating the order. Does not include the delivery fee",
        security = @SecurityRequirement(name = "Bearer Authentication"),
        tags = {"Orders"}
    )
    public ResponseEntity<BigDecimal> calculateTotal(@Valid @RequestBody List<OrderItemReqDTO> items) {
        BigDecimal total = orderService.calculateOrderTotal(items);
        return ResponseEntity.ok(total);
    }

}