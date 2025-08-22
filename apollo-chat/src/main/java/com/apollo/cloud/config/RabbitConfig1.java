package com.apollo.cloud.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/4/22 12:40
 */
//@Configuration
public class RabbitConfig1 {
    public static final String EXCHANGE_NAME = "chat.exchange";
    public static final String FRIEND_QUEUE = "chat.friend.queue";
    public static final String GROUP_QUEUE = "chat.group.queue";
    public static final String STORE_QUEUE = "chat.store.queue";

    @Bean
    public DirectExchange exchange() {
        return new DirectExchange(EXCHANGE_NAME);
    }

    @Bean
    public Queue friendQueue() {
        return new Queue(FRIEND_QUEUE);
    }

    @Bean
    public Queue groupQueue() {
        return new Queue(GROUP_QUEUE);
    }

    @Bean
    public Queue storeQueue() {
        return new Queue(STORE_QUEUE);
    }

    @Bean
    public Binding friendBinding(Queue friendQueue, DirectExchange exchange) {
        return BindingBuilder.bind(friendQueue).to(exchange).with("friend.key");
    }

    @Bean
    public Binding groupBinding(Queue groupQueue, DirectExchange exchange) {
        return BindingBuilder.bind(groupQueue).to(exchange).with("group.key");
    }

    @Bean
    public Binding storeBinding(Queue storeQueue, DirectExchange exchange) {
        return BindingBuilder.bind(storeQueue).to(exchange).with("store.key");
    }
}
