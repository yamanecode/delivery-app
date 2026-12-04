package com.deliverytech.delivery_api.service;

import java.math.BigDecimal;
import java.util.List;

import com.deliverytech.delivery_api.dto.req.OrderItemReqDTO;
import com.deliverytech.delivery_api.dto.req.OrderReqDTO;
import com.deliverytech.delivery_api.dto.res.OrderResDTO;
import com.deliverytech.delivery_api.enums.OrderStatus;

/*
 * Contract for the Order service layer.
 *
 * It must be an INTERFACE (not a class), because OrderServiceImpl
 * does "implements OrderService". Annotations like @Service and @Transactional
 * go on the implementation, not here.
 */
public interface OrderService {

    OrderResDTO createOrder(OrderReqDTO dto);

    OrderResDTO findOrderById(Long id);

    List<OrderResDTO> findOrdersByClient(Long clientId);

    OrderResDTO updateOrderStatus(Long id, OrderStatus newStatus);

    BigDecimal calculateOrderTotal(List<OrderItemReqDTO> items);

    void cancelOrder(Long id);

}