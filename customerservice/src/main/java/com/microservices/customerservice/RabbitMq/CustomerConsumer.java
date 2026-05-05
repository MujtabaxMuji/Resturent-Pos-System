package com.microservices.customerservice.RabbitMq;

import com.microservices.customerservice.config.RabbitMqConfig;
import com.microservices.customerservice.dto.CustomerEvent;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class CustomerConsumer {

    @RabbitListener(queues = RabbitMqConfig.CUSTOMER_QUEUE)
    public void consume(CustomerEvent event) {

        System.out.println("Customer Event received:"+event.getCustomerId());

        System.out.println("Customer ID: " + event.getCustomerId());
        System.out.println("Name: " + event.getName());
        System.out.println("Email: " + event.getEmail());
        System.out.println("Phone: " + event.getPhone());
        System.out.println("Action: " + event.getAction());

        System.out.println("--------------------------------------");
    }
}