package com.apollo.cloud.server;

import com.alibaba.fastjson2.JSONObject;
import com.apollo.cloud.config.RabbitConfig;
import com.apollo.cloud.config.RabbitConfig1;
import com.apollo.cloud.entity.ChatMessage;
import com.apollo.cloud.service.ChatService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/3/25 上午10:32
 */
@Component
public class MyWebSocketHandler extends TextWebSocketHandler {
    @Autowired
    private RabbitTemplate rabbitTemplate;


    @Autowired
    private ChatService chatService;

    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        // 将收到的消息转换成 ChatMessage 对象
        ChatMessage chatMessage = JSONObject.parseObject(message.getPayload(), ChatMessage.class);
        // 判断如果 toGroup 字段为 null，则为好友聊天，否则为群聊
        if(Objects.equals(chatMessage.getIsGroup(), "0")) {
            // 尝试获取目标好友的session
            WebSocketSession targetSession = ChatMessageListener.sessionMap.get(chatMessage.getToId());
            if (targetSession == null || !targetSession.isOpen()) {

                // 好友离线时，构造系统提示消息返回给发送者
                ChatMessage systemMsg = new ChatMessage();
                systemMsg.setFromId("系统提示");
                systemMsg.setToId(chatMessage.getFromId());
                systemMsg.setSendText("好友未上线，消息已保存，稍后会送达");
                systemMsg.setSendTime(LocalDateTime.now());
                String sysMsgJson = JSONObject.toJSONString(systemMsg);
                session.sendMessage(new TextMessage(sysMsgJson));
            } else {
                // 好友在线，直接转发消息
                // 好友聊天，路由到 friend.key
                rabbitTemplate.convertAndSend(RabbitConfig1.EXCHANGE_NAME, "friend.key", message.getPayload());
            }
        } else {
            // 群聊
            rabbitTemplate.convertAndSend(RabbitConfig1.EXCHANGE_NAME, "group.key", message.getPayload());
        }
//        rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE_NAME, "store.key", message.getPayload());
    }
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String onlyId = session.getPrincipal() != null ? session.getPrincipal().getName() : "anonymous";
        ChatMessageListener.sessionMap.put(onlyId, session);
        // 查询该用户的好友 onlyId 列表
        List<String> friendIds = chatService.findFriendIds(onlyId);
        for(String friendId : friendIds) {
            // 判断好友是否在线
            WebSocketSession friendSession = ChatMessageListener.sessionMap.get(friendId);
            if(friendSession != null && friendSession.isOpen()){
                // 构造系统提示消息，使用特殊标志，比如把 fromId 拼接上 "系统提示"
                ChatMessage systemMsg = new ChatMessage();
                systemMsg.setFromId("系统提示");
                systemMsg.setToId(friendId);
                systemMsg.setSendText(onlyId + " 已上线");
                systemMsg.setSendTime(LocalDateTime.now());
                // 将消息发送给好友
                String msgJson = JSONObject.toJSONString(systemMsg);
                friendSession.sendMessage(new TextMessage(msgJson));
            }
        }
        System.out.println("User " + onlyId + " connected");
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        String onlyId = session.getPrincipal() != null ? session.getPrincipal().getName() : "anonymous";

        ChatMessageListener.sessionMap.remove(onlyId);
        System.out.println("User " + onlyId + " disconnected");
    }
}
