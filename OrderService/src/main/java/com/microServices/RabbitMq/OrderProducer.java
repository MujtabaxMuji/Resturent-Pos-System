package com.microServices.RabbitMq;
import com.microServices.Config.RabbitMQConfig;
import com.microServices.Dto.OrderResponse;
import com.microServices.Dto.PaymentEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class OrderProducer {

    private final RabbitTemplate rabbitTemplate;
    public OrderProducer(RabbitTemplate rabbitTemplate){
        this.rabbitTemplate=rabbitTemplate;
    }
    public void sendToOrder(OrderResponse response){

        System.out.println("Send Order to order-queue: " +response.getOrderId());
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE,
                RabbitMQConfig.ORDER_ROUTING,
                response
        );
    }
    public void sendToPayment(PaymentEvent event){
        System.out.println("Send to payment-queue: " +event.getOrderId());
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE,
                RabbitMQConfig.PAYMENT_ROUTING,
                event);
    }
}