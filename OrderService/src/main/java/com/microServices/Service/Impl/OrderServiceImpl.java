package com.microServices.Service.Impl;

import com.microServices.Dto.OrderItemResponse;
import com.microServices.Dto.OrderItemDto;
import com.microServices.Dto.OrderRequest;
import com.microServices.Dto.OrderResponse;
import com.microServices.Dto.PaymentEvent;
import com.microServices.Entity.Order;
import com.microServices.Entity.OrderItem;
import com.microServices.RabbitMq.OrderProducer;
import com.microServices.Repository.OrderRepository;
import com.microServices.Service.OrderServices;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class OrderServiceImpl implements OrderServices {

    private final OrderRepository repository;
    private final OrderProducer orderProducer;

    @Override
    public Order getOrderEntityById(Long id) {
        return repository.findById(id).
                orElseThrow(() -> new RuntimeException("Order not found"));
    }

    @Override
    public OrderResponse createOrder(OrderRequest request) {

        // Validate items
        for (OrderItemDto item : request.getItems()) {
            if (item.getPrice() == null) {
                throw new RuntimeException("Price cannot be null for product " + item.getProductId());
            }
        }

        // Create Order
        Order order = Order.builder()
                .customerId(request.getCustomerId())
                .status(Order.OrderStatus.PENDING)
                .build();

        // Map Order Items
        List<OrderItem> items = request.getItems().stream()
                .map(i -> OrderItem.builder()
                        .productId(i.getProductId())
                        .productName(i.getProductName())
                        .quantity(i.getQuantity())
                        .price(i.getPrice())
                        .order(order)
                        .build())
                .collect(Collectors.toList());

        order.setItems(items);

        // Calculate total
        BigDecimal total = items.stream()
                .map(i -> i.getPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        order.setTotalAmount(total);

        Order savedOrder = repository.save(order);

        // Map response items
        List<OrderItemResponse> itemResponses = savedOrder.getItems().stream()
                .map(i -> OrderItemResponse.builder()
                        .productId(i.getProductId())
                        .productName(i.getProductName())
                        .quantity(i.getQuantity())
                        .price(i.getPrice())
                        .build())
                .collect(Collectors.toList());

        OrderResponse response = OrderResponse.builder()
                .orderId(savedOrder.getId())
                .customerId(savedOrder.getCustomerId())
                .totalAmount(savedOrder.getTotalAmount())
                .status(savedOrder.getStatus().name())
                .items(itemResponses)
                .build();

        // Send events
        orderProducer.sendToOrder(response);
        orderProducer.sendToPayment(new PaymentEvent(
                savedOrder.getId(),
                savedOrder.getTotalAmount().doubleValue(),
                "CREATED"
        ));

        return response;
    }

    @Override
    public OrderResponse getOrderById(Long id) {
        Order order = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        List<OrderItemResponse> itemResponses = order.getItems().stream()
                .map(i -> OrderItemResponse.builder()
                        .productId(i.getProductId())
                        .productName(i.getProductName())
                        .quantity(i.getQuantity())
                        .price(i.getPrice())
                        .build())
                .collect(Collectors.toList());

        return OrderResponse.builder()
                .orderId(order.getId())
                .customerId(order.getCustomerId())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus().name())
                .items(itemResponses)
                .build();
    }

    @Override
    public List<OrderResponse> getAllOrder() {
        return repository.findAll().stream()
                .map(order -> {
                    List<OrderItemResponse> itemResponses = order.getItems().stream()
                            .map(i -> OrderItemResponse.builder()
                                    .productId(i.getProductId())
                                    .productName(i.getProductName())
                                    .quantity(i.getQuantity())
                                    .price(i.getPrice())
                                    .build())
                            .collect(Collectors.toList());

                    return OrderResponse.builder()
                            .orderId(order.getId())
                            .customerId(order.getCustomerId())
                            .totalAmount(order.getTotalAmount())
                            .status(order.getStatus().name())
                            .items(itemResponses)
                            .build();
                }).collect(Collectors.toList());
    }

    @Override
    public void updateOrderStatus(Long id, Order.OrderStatus status) {
        Order order = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        order.setStatus(status);
        repository.save(order);
        log.info("Order {} status updated to {}", id, status);
    }
}