package com.microServices.RabbitMq;
import com.microServices.Config.RabbitMQConfig;
import com.microServices.Dto.PaymentEvent;
import com.microServices.Entity.Order;
import com.microServices.Service.Impl.OrderServiceImpl;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class OrderConsumer {

    private final OrderServiceImpl service;
    public OrderConsumer(OrderServiceImpl service){
        this.service=service;
    }

    public void consumeOrder(Order order){

        System.out.println("Muji_X Order Recive from RabbitMq: ");
        System.out.println("orderId: " +order.getId());
        System.out.println("CustomerId" +order.getCustomerId());
        System.out.println("Total Amount: " +order.getTotalAmount());
        System.out.println("Status: " +order.getStatus());

        if (order.getItems()!= null){
            System.out.println("Items: ");
            order.getItems().forEach(item->{
                System.out.println("ProductID: " +item.getProductId());
                System.out.println("Name: " +item.getProductName());
                System.out.println("Price: " +item.getPrice());
                System.out.println("Quantity: " +item.getQuantity());
            });
            System.out.println("------------------------------------------");

        }

    }
    @RabbitListener(queues = RabbitMQConfig.PAYMENT_QUEUE)
    public void consumePayment(PaymentEvent paymentEvent){

        System.out.println("Received PaymentEvent From RabbitMq: " + paymentEvent.getStatus());

        if(!"PAID".equalsIgnoreCase(paymentEvent.getStatus())){
            System.out.println("Ignoring Status: " + paymentEvent.getStatus());
            return;
        }

        try {
            Order order = service.getOrderEntityById(paymentEvent.getOrderId());
            if(order.getStatus() == Order.OrderStatus.PAID){
                System.out.println("Order " + order.getId() + " already PAID, ignoring duplicate event");
                return;
            }

            Order.OrderStatus status =
                    Order.OrderStatus.valueOf(paymentEvent.getStatus().toUpperCase());

            service.updateOrderStatus(paymentEvent.getOrderId(), status);
            System.out.println("Order status updated to " + status + " for Order: " + paymentEvent.getOrderId());

        } catch (IllegalArgumentException e) {
            System.out.println("Invalid status received: " + paymentEvent.getStatus());
        } catch (Exception e) {
            System.out.println("Error processing payment event: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }
}