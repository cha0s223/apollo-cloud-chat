package com.apollo.cloud.server;

import com.alibaba.fastjson2.JSONObject;
import com.apollo.cloud.config.DynamicQueueListenerManager;
import com.apollo.cloud.config.RabbitConfig;
import com.apollo.cloud.entity.ChatMessage;
import com.apollo.cloud.service.ChatService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/4/22 12:36
 */
@Service
public class UserConnectionService  {


    private Map<String, WebSocketSession> sessionMap = new ConcurrentHashMap<>();


    @Autowired
    private AmqpAdmin amqpAdmin;

    @Autowired
    private DynamicQueueListenerManager dynamicQueueManager;



    // 存储用户ID和WebSocket会话的映射关系
    private final Map<String, WebSocketSession> userSessions = new ConcurrentHashMap<>();


//    WebSocketSession receiverSession = getSession(userId);
//        if (receiverSession != null && receiverSession.isOpen()) {
//        try {
//            message.setType("receive");
//            receiverSession.sendMessage(new TextMessage(JSONObject.toJSONString(message)));
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//    }
//
//    // 3. 发送到发送者的WebSocket，让发送者也能获取到消息ID
//    WebSocketSession senderSession = getSession(message.getFromId());
//        if (senderSession != null && senderSession.isOpen() && !message.getFromId().equals(userId)) {
//        try {
//            // 增加一个标记，表明这是一个消息回执，避��前端重复显示
//            message.setType("message_receipt");
//            senderSession.sendMessage(new TextMessage(JSONObject.toJSONString(message)));
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//    }
    /**
     * 用户连接时，创建用户队列并绑定到交换机
     */
    public void userConnected(String userId, WebSocketSession session) {
        sessionMap.put(userId, session);

        // 为用户创建专属队列并绑定到交换机
        String queueName = RabbitConfig.getUserQueueName(userId);
        Queue queue = new Queue(queueName, true);
        amqpAdmin.declareQueue(queue);

        Binding binding = BindingBuilder.bind(queue)
                .to(new DirectExchange(RabbitConfig.CHAT_EXCHANGE))
                .with(RabbitConfig.getUserRoutingKey(userId));
        amqpAdmin.declareBinding(binding);

        // 添加队列到动态监听管理器
        dynamicQueueManager.addQueueToListener(queueName);
    }

    /**
     * 用户断开连接时，清理资源
     */
    public void userDisconnected(String userId) {
        // 从sessionMap中移除用户会话
        sessionMap.remove(userId);

        // 删除用户队列和绑定关系
        String queueName = RabbitConfig.getUserQueueName(userId);
        Queue queue = new Queue(queueName, true);
        amqpAdmin.deleteQueue(queueName);

        Binding binding = BindingBuilder.bind(queue)
                .to(new DirectExchange(RabbitConfig.CHAT_EXCHANGE))
                .with(RabbitConfig.getUserRoutingKey(userId));
        amqpAdmin.removeBinding(binding);

        // 从动态监听器中移除队列
        dynamicQueueManager.removeQueueFromListener(queueName);
    }

    /**
     * 用户断开连接时，清理资源
     */
    public WebSocketSession getSession(String userId) {
        return sessionMap.get(userId);
    }

    // 为群组创建专属队列
    public void createGroupQueue(String groupId) {
        String queueName = RabbitConfig.getGroupQueueName(groupId);
        // 判断队列是否存在
        if (amqpAdmin.getQueueProperties(queueName) == null) {
            // 队列不存在，创建队列并绑定
            Queue queue = new Queue(queueName, true);
            amqpAdmin.declareQueue(queue);
            Binding binding = BindingBuilder
                    .bind(queue)
                    .to(new DirectExchange(RabbitConfig.CHAT_EXCHANGE))
                    .with(RabbitConfig.getGroupRoutingKey(groupId));
            amqpAdmin.declareBinding(binding);
            // 动态监听
            dynamicQueueManager.addQueueToListener(queueName);
        }
    }

    /**
     * 订阅用户到所属的群组
     */
    /**
     * 订阅用户到所属的群组
     */
//    private void subscribeUserToGroups(String userId, String userQueueName) {
//        // 1. 查询用户所属的所有群组ID
//        List<String> userGroupIds = chatService.getUserAllGroups(userId);
//
//        // 2. 遍历每个群组，创建绑定关系
//        for (String groupId : userGroupIds) {
//            // 为群组创建队列（如果不存在）
//            String groupQueueName = RabbitConfig.getGroupQueueName(groupId);
//
//            // 检查群组队列是否存在
//            Properties groupQueueProps = rabbitAdmin.getQueueProperties(groupQueueName);
//            if (groupQueueProps == null) {
//                // 队列不存在，创建新队列
//                Queue groupQueue = new Queue(groupQueueName, true, false, false);
//                rabbitAdmin.declareQueue(groupQueue);
//
//                // 创建群组消息的路由键
//                String groupRoutingKey = RabbitConfig.getGroupRoutingKey(groupId);
//
//                // 将群组队列与交换机绑定
//                Binding exchangeBinding = BindingBuilder.bind(groupQueue)
//                        .to(chatExchange)
//                        .with(groupRoutingKey);
//                rabbitAdmin.declareBinding(exchangeBinding);
//                // 添加到动态监听器
//                dynamicQueueManager.addQueueToListener(groupQueueName);
//            }
//
//            // 创建从群组队列到用户队列的绑定
//            // 检查绑定是否存在的直接方法较复杂，通常直接声明即可
//            // RabbitMQ 会忽略已存在的相同绑定
//            String groupRoutingKey = RabbitConfig.getGroupRoutingKey(groupId);
//            Binding userBinding = BindingBuilder.bind(new Queue(userQueueName))
//                    .to(chatExchange)
//                    .with(groupRoutingKey);
//            rabbitAdmin.declareBinding(userBinding);
//    }
//    }


}
