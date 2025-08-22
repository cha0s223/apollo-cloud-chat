package com.apollo.cloud.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/4/29 10:50
 */
@Configuration
public class RabbitConfig {
    public static final String UPDATE_EXCHANGE = "better.update.exchange";
    public static final String UPDATE_QUEUE = "better.update.queue";
    public static final String UPDATE_ROUTING_KEY = "better.update.chat.data";

    @Bean
    public DirectExchange updateExchange() {
        return new DirectExchange(UPDATE_EXCHANGE);
    }

    @Bean
    public Queue updateQueue() {
        return new Queue(UPDATE_QUEUE);
    }

    @Bean
    public Binding updateBinding(Queue updateQueue, DirectExchange updateExchange) {
        return BindingBuilder.bind(updateQueue).to(updateExchange).with(UPDATE_ROUTING_KEY);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter());
        return template;
    }

}
