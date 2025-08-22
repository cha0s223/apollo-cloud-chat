package com.apollo.cloud.config;


import jakarta.annotation.PostConstruct;
import lombok.Data;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.listener.SimpleMessageListenerContainer;
import org.springframework.amqp.rabbit.listener.adapter.MessageListenerAdapter;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.Executors;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/3/25 上午11:11
 */
@Configuration
public class RabbitConfig {

// 交换机名称
    public static final String CHAT_EXCHANGE = "better.chat.exchange";

    public static final String UPDATE_EXCHANGE = "better.update.exchange";
    public static final String UPDATE_QUEUE = "better.update.queue";
    public static final String UPDATE_ROUTING_KEY = "better.update.chat.data";

    // 用于创建用户队列的方法
    public static String getUserQueueName(String userId) {
        return "better.queue.user." + userId;
    }

    // 用于创建群组队列的方法
    public static String getGroupQueueName(String groupId) {
        return "better.queue.group." + groupId;
    }

    // 用户消息路由键模板
    public static String getUserRoutingKey(String userId) {
        return "better.chat.user." + userId;
    }


    // 群组消息路由键模板
    public static String getGroupRoutingKey(String groupId) {
        return "better.chat.group." + groupId;
    }

    @Bean
    public DirectExchange chatExchange() {
        return new DirectExchange(CHAT_EXCHANGE);
    }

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


    @Bean
    public RabbitAdmin rabbitAdmin(ConnectionFactory connectionFactory){
        RabbitAdmin rabbitAdmin = new RabbitAdmin(connectionFactory);
        rabbitAdmin.setAutoStartup(true);
        return rabbitAdmin;
    }

}
