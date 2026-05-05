package com.microservices.customerservice.RabbitMq;
import com.microservices.customerservice.config.RabbitMqConfig;
import com.microservices.customerservice.dto.CustomerEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class CustomerProducer {

    private final RabbitTemplate template;
    public CustomerProducer(RabbitTemplate template){
        this.template=template;
    }

    public void sendToCustomer(CustomerEvent event){
        System.out.println("Sending to customer-queue: " +event.getCustomerId());

        template.convertAndSend(
                RabbitMqConfig.EXCHANGE,
                RabbitMqConfig.CUSTOMER_ROUTING,
                event
        );
    }

}