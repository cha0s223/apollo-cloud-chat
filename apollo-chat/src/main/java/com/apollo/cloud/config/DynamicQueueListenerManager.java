package com.apollo.cloud.config;


import com.apollo.cloud.server.ChatMessageListener;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.AcknowledgeMode;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.listener.SimpleMessageListenerContainer;
import org.springframework.amqp.rabbit.listener.adapter.MessageListenerAdapter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/4/24 14:46
 */
@Component
@Slf4j
public class DynamicQueueListenerManager {

    @Autowired
    private ConnectionFactory connectionFactory;

    @Autowired
    @Lazy
    private ChatMessageListener chatMessageListener;

    private SimpleMessageListenerContainer container;

    @PostConstruct
    public void init() {
        container = new SimpleMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        container.setMessageListener(message -> {
            try {
                chatMessageListener.processMessage(message);
            } catch (Exception e) {
                log.error("处理消息失败", e);
            }
        });
        container.start();
    }

    public void addQueueToListener(String queueName) {
        if (container.getQueueNames() == null || !Arrays.asList(container.getQueueNames()).contains(queueName)) {
            container.addQueueNames(queueName);
        }
    }

    public void removeQueueFromListener(String queueName) {
        container.removeQueueNames(queueName);
    }
}
