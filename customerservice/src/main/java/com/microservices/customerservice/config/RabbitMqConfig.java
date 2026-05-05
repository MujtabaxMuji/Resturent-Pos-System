package com.microservices.customerservice.config;

import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.amqp.core.Queue;


@Configuration
public class RabbitMqConfig {

    public static final String PAYMENT_QUEUE="payment-queue";
    public static final String EXCHANGE="microservices-exchange";
    public static final String PAYMENT_ROUTING="payment-routing";
    public static final String CUSTOMER_QUEUE="customer-queue";
    public static final String CUSTOMER_ROUTING= "customer-routing";

    @Bean
    public Queue PaymentQueue(){
        return new Queue(PAYMENT_QUEUE);
    }
    @Bean
    public TopicExchange exchange(){
        return new TopicExchange(EXCHANGE);
    }
    @Bean
    public Binding paymentBinding(){
        return BindingBuilder.bind(PaymentQueue())
                .to(exchange())
                .with(PAYMENT_ROUTING);
    }
    @Bean
    public Queue customerQueue(){
        return new Queue(CUSTOMER_QUEUE);
    }
    @Bean
    public Binding customerBinding(){
        return BindingBuilder.bind(customerQueue())
                .to(exchange())
                .with(RabbitMqConfig.CUSTOMER_ROUTING);
    }

    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter(){
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate template (ConnectionFactory factory){
        RabbitTemplate template=new RabbitTemplate(factory);
        template.setMessageConverter(jackson2JsonMessageConverter());
        return template;
    }

}