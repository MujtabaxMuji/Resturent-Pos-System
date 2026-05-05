package com.microServices.Controller;

import com.microServices.Dto.OrderRequest;
import com.microServices.Dto.OrderResponse;
import com.microServices.Entity.Order;
import com.microServices.Entity.OrderItem;
import com.microServices.RabbitMq.OrderProducer;
import com.microServices.Service.OrderServices;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    @Autowired
    private final OrderServices service;

    @Autowired
    private final OrderProducer producer;
    @PostMapping("/publish")
    public String createOrderAndSend(@RequestBody OrderRequest request) {

        OrderResponse orderResponse = service.createOrder(request);

        Order order = mapToEntity(orderResponse);

        producer.sendToOrder(orderResponse);

        return "Order saved and sent to RabbitMQ: " + order.getId();
    }

    private Order mapToEntity(OrderResponse response) {
        List<OrderItem> items = response.getItems().stream().map(itemResp -> {
            OrderItem item = new OrderItem();
            item.setProductId(itemResp.getProductId());
            item.setProductName(itemResp.getProductName());
            item.setQuantity(itemResp.getQuantity());
            item.setPrice(itemResp.getPrice());
            return item;
        }).toList();

        Order order = Order.builder()
                .id(response.getOrderId()) // existing ID from DB
                .customerId(response.getCustomerId())
                .totalAmount(response.getTotalAmount())
                .status(Order.OrderStatus.valueOf(response.getStatus()))
                .items(items)
                .build();

        items.forEach(i -> i.setOrder(order)); // link items to order
        return order;
    }

    @GetMapping("/test")
    public String test() {
        System.out.println("=====> Service B has been hit! <=====");
        return "OrderService working";
    }
    @GetMapping("/{id}")
    public OrderResponse getOrderById(@PathVariable Long id) {
        return service.getOrderById(id);
    }
    @GetMapping
    public List<OrderResponse> getAllOrders() {
        return service.getAllOrder();
    }
    @PutMapping("/{id}/status")
    public String updateOrderStatus(@PathVariable Long id,
                                    @RequestParam String status) {

        Order.OrderStatus orderStatus=Order.OrderStatus.valueOf(status.toUpperCase());
        return "Order status updated successfully";
    }

}