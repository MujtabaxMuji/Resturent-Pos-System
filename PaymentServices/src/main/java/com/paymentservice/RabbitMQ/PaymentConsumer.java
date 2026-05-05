package com.paymentservice.RabbitMQ;

import com.paymentservice.Dto.PaymentEvent;
import com.paymentservice.Entity.Payment;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import com.paymentservice.client.OrderClient;
@Service
public class PaymentConsumer {

    private final OrderClient client;
    public PaymentConsumer(OrderClient client){
        this.client=client;
    }

    @RabbitListener(queues = "payment-queue")
    public void consumePayment(PaymentEvent event) {



        System.out.println("Payment Received From Order: " +event.getOrderId());
        client.changeOrderStatus(event.getOrderId(),"PAID");
        System.out.println("Order status updated to PAID for Order: " + event.getOrderId());
        System.out.println("-----------------Muji_X-----------------");
    }
}