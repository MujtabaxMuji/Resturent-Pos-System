package com.microServices.Config;

import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String ORDER_QUEUE="order-queue";
    public static final String PAYMENT_QUEUE="payment-queue";
    public static final String EXCHANGE="microservices-exchange";
    public static final String ORDER_ROUTING="order-routing";
    public static final String PAYMENT_ROUTING="payment-routing";

    @Bean
    public Queue orderqueue(){
        return new Queue(ORDER_QUEUE);
    }
    @Bean
    public Queue paymentqueue(){
        return new Queue(PAYMENT_QUEUE);
    }
    @Bean
    public TopicExchange exchange(){
        return new TopicExchange(EXCHANGE);
    }
    @Bean
    public Binding orderbinding(){
        return BindingBuilder.bind(orderqueue()).to(exchange()).with(ORDER_ROUTING);
    }

    @Bean
    public Binding paymentbinding(){
        return BindingBuilder.bind(paymentqueue()).to(exchange()).with(PAYMENT_ROUTING);
    }
    @Bean
    public MessageConverter jasonMessageConverter(){
        return new Jackson2JsonMessageConverter();
    }
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory){
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jasonMessageConverter());
        return template;
    }
}
