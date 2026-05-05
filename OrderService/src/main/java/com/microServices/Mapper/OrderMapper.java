package com.microServices.Mapper;

import com.microServices.Dto.OrderRequest;
import com.microServices.Dto.OrderResponse;
import com.microServices.Dto.OrderItemDto;
import com.microServices.Dto.OrderItemResponse;
import com.microServices.Entity.Order;
import com.microServices.Entity.OrderItem;

import java.util.List;
import java.util.stream.Collectors;

public class OrderMapper {

    // OrderRequest DTO ko Order Entity me convert kare
    public static Order mapToEntity(OrderRequest request) {
        List<OrderItem> items = request.getItems().stream()
                .map(OrderMapper::mapItemToEntity)
                .collect(Collectors.toList());

        Order order = Order.builder()
                .customerId(request.getCustomerId())
                .status(Order.OrderStatus.PENDING)
                .items(items)
                .build();

        // Order ko har OrderItem ke sath link karna
        items.forEach(item -> item.setOrder(order));

        return order;
    }

    private static OrderItem mapItemToEntity(OrderItemDto itemDto) {
        return OrderItem.builder()
                .productId(itemDto.getProductId())
                .productName(itemDto.getProductName())
                .quantity(itemDto.getQuantity())
                .price(itemDto.getPrice())
                .build();
    }

    // Order Entity ko OrderResponse DTO me convert kare
    public static OrderResponse mapToResponse(Order order) {
        List<OrderItemResponse> items = order.getItems().stream()
                .map(OrderMapper::mapItemToResponse)
                .collect(Collectors.toList());

        return OrderResponse.builder()
                .orderId(order.getId())
                .customerId(order.getCustomerId())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus().name())
                .items(items)
                .build();
    }

    private static OrderItemResponse mapItemToResponse(OrderItem item) {
        return OrderItemResponse.builder()
                .productId(item.getProductId())
                .productName(item.getProductName())
                .quantity(item.getQuantity())
                .price(item.getPrice())
                .build();
    }
}
