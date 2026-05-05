package com.paymentservice.RabbitMQ;

import com.paymentservice.Dto.PaymentEvent;
import com.paymentservice.config.RabbitMqConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class PaymentProducer {

    private final RabbitTemplate template;
    public PaymentProducer(RabbitTemplate template){
        this.template=template;
    }
    public void sendPaymentEvent(PaymentEvent event){

        System.out.println("Sending Payment Event for Order: " +event.getOrderId());
        template.convertAndSend(
                RabbitMqConfig.EXCHANGE,
                RabbitMqConfig.PAYMENT_ROUTING,
                event
        );
        System.out.println("Payment Event Sent Successfully!: ");
    }


}