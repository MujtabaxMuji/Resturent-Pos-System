package com.microServices.Service;

import com.microServices.Dto.OrderRequest;
import com.microServices.Dto.OrderResponse;
import com.microServices.Entity.Order;

import java.util.List;

public interface OrderServices {

    Order getOrderEntityById(Long id);
    OrderResponse createOrder(OrderRequest request);

    OrderResponse getOrderById(Long id);

    List<OrderResponse> getAllOrder();

    void updateOrderStatus(Long id, Order.OrderStatus status);
}