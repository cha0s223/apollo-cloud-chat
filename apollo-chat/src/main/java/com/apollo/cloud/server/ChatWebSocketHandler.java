package com.apollo.cloud.server;

import com.alibaba.fastjson2.JSONObject;
import com.apollo.cloud.config.RabbitConfig;
import com.apollo.cloud.entity.ChatMessage;
import com.apollo.cloud.service.ChatService;
import com.apollo.cloud.utils.JWTUtils;
import com.auth0.jwt.interfaces.Claim;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/4/22 12:41
 */
@Component
@Slf4j
public class ChatWebSocketHandler extends TextWebSocketHandler {

    @Autowired
    private ChatService chatService;

    @Autowired
    private UserConnectionService userConnectionService;


    @Autowired
    private RabbitTemplate rabbitTemplate;

    // 心跳相关常量
    private static final String HEARTBEAT_TYPE = "heartbeat";
    private static final String HEARTBEAT_RESULT_TYPE = "heartbeat_result";
    private static final String HEARTBEAT_VALID_TEXT = "valid";
    private static final CloseStatus INVALID_TOKEN_STATUS = new CloseStatus(4001, "Invalid or expired token");


    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        ChatMessage chatMessage = JSONObject.parseObject(message.getPayload(), ChatMessage.class);
        chatMessage.setSendTime(LocalDateTime.now());

        // 处理心跳消息
        if (HEARTBEAT_TYPE.equals(chatMessage.getType())) {
            processHeartbeat(session, chatMessage);
            return; // 心跳消息处理完毕，不再执行后续逻辑
        }

        if (Objects.equals(chatMessage.getIsGroup(), "0")) {
            // 私聊消息
            processPrivateMessage(session, chatMessage);
        } else {
            // 群聊消息
            processGroupMessage(chatMessage);
        }
    }

    private void processHeartbeat(WebSocketSession session, ChatMessage heartbeatMessage) throws IOException {
        String token = heartbeatMessage.getSendText();
        String userId = extractUserId(session); // 可以获取 userId 用于日志或进一步验证
//        log.info("Received heartbeat from user: {} with token", userId);

        Map<String, Claim> stringClaimMap = JWTUtils.verifyToken(token);
        String onlyId = stringClaimMap.get("onlyId").asString();
        // 验证 Token
        if (onlyId!=null&&onlyId.equals(session.getPrincipal().getName())) {
            // Token 有效，发送心跳响应
            ChatMessage heartbeatResult = new ChatMessage();
            heartbeatResult.setType(HEARTBEAT_RESULT_TYPE);
            heartbeatResult.setSendText(HEARTBEAT_VALID_TEXT);
            heartbeatResult.setSendTime(LocalDateTime.now());
            session.sendMessage(new TextMessage(JSONObject.toJSONString(heartbeatResult)));
//            log.info("Sent heartbeat result to user: {}", userId);
        } else {
            // Token 无效或过期，关闭连接
//            log.warn("Invalid or expired token received in heartbeat from user: {}. Closing session.", userId);
            session.close(INVALID_TOKEN_STATUS);
        }
    }


    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        // 获取用户ID
        String userId = extractUserId(session);
        log.info("用户 {} 已连接到WebSocket", userId);

        // 将用户会话保存到UserConnectionService
        userConnectionService.userConnected(userId, session);

        // 查询用户所属的群组，并为每个群组创建队列（如果不存在）
        List<String> userGroups = chatService.getUserAllGroups(userId);
        for (String groupId : userGroups) {
            userConnectionService.createGroupQueue(groupId);
        }
        ChatMessage chatMessage=new ChatMessage();
        chatMessage.setFromId("系统提示");
        chatMessage.setType("establish_message");
        chatMessage.setToId(userId);
        chatMessage.setSendText("成功加入聊天");
        session.sendMessage(new TextMessage(JSONObject.toJSONString(chatMessage)));
        // 查询该用户的好友列表
        List<String> friendIds = chatService.findFriendIds(userId);
        for (String friendId : friendIds) {
            // 判断好友是否在线
            WebSocketSession friendSession = userConnectionService.getSession(friendId);
            if (friendSession != null && friendSession.isOpen()) {
                // 发送在线通知
                sendSystemMessage(friendSession,userId+"已上线");
            }
        }

    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        String userId = extractUserId(session);
        log.info("用户 {} 断开WebSocket连接", userId);
        // 从UserConnectionService中移除用户会话
        userConnectionService.userDisconnected(userId);

    }

    private void processPrivateMessage(WebSocketSession session, ChatMessage chatMessage) throws IOException {
        chatMessage.setSendTime(LocalDateTime.now());
        String oldId=chatMessage.getId();
        Integer id = chatService.saveMessage(chatMessage);
        chatMessage.setId(id.toString()+"split"+oldId);
        if (userConnectionService.getSession(chatMessage.getToId()) == null) {
            // 好友离线处理逻辑
            sendSystemMessage(session, "好友未上线，消息已保存，稍后会送达");

            chatMessage.setType("message_receipt");
            session.sendMessage(new TextMessage(JSONObject.toJSONString(chatMessage)));
        } else {
            // 好友在线，发送消息到RabbitMQ
            chatMessage.setType("message_receipt");
            String routingKey = RabbitConfig.getUserRoutingKey(chatMessage.getToId());
            rabbitTemplate.convertAndSend(RabbitConfig.CHAT_EXCHANGE, routingKey, chatMessage);
            sendReceiptMessage(chatMessage);
        }
    }

    private void processGroupMessage(ChatMessage chatMessage) throws IOException {
        chatMessage.setSendTime(LocalDateTime.now());
        String oldId=chatMessage.getId();
        Integer messageId = chatService.saveMessage(chatMessage);
        chatMessage.setId(messageId.toString()+"split"+oldId);
        // 获取群组所有成员
        List<String> groupMembers = chatService.getGroupUsers(chatMessage.getToId());

        // 向每个群组成员发送消息
        for (String memberId : groupMembers) {
            // 不给发送者自己发送消息
            if (!memberId.equals(chatMessage.getFromId())) {
                String routingKey = RabbitConfig.getUserRoutingKey(memberId);
                rabbitTemplate.convertAndSend(RabbitConfig.CHAT_EXCHANGE, routingKey, chatMessage);
            }
        }

        // 存储消息
//        Integer id = chatService.saveMessage(chatMessage);

        // 发送回执给发送者
        sendReceiptMessage(chatMessage);

    }

    private void sendSystemMessage(WebSocketSession session, String content) throws IOException {

        ChatMessage systemMsg = new ChatMessage();
        systemMsg.setFromId("系统提示");
        systemMsg.setType("system_message");
        systemMsg.setToId(extractUserId(session));
        systemMsg.setSendText(content);
        systemMsg.setSendTime(LocalDateTime.now());
        session.sendMessage(new TextMessage(JSONObject.toJSONString(systemMsg)));
    }

    private void sendReceiptMessage(ChatMessage chatMessage) throws IOException {
        WebSocketSession senderSession = userConnectionService.getSession(chatMessage.getFromId());
        if (senderSession != null && senderSession.isOpen()) {
//            chatMessage.setId(id.toString());
            chatMessage.setType("message_receipt");
            try {
                senderSession.sendMessage(new TextMessage(JSONObject.toJSONString(chatMessage)));
            } catch (IOException e) {
                log.error("发送群聊消息回执失败", e);
            }
        }
    }

//    @Override
//    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
//        ChatMessage chatMessage = JSONObject.parseObject(message.getPayload(), ChatMessage.class);
//
//        // 根据消息类型选择不同的路由方式
//        if (Objects.equals(chatMessage.getIsGroup(), "0")) {
//            // 私聊消息
//            // 好友离线时，构造系统提示消息返回给发送者
//            if (userConnectionService.getSession(chatMessage.getToId()) == null) {
//                ChatMessage systemMsg = new ChatMessage();
//                systemMsg.setFromId("系统提示");
//                systemMsg.setType("system_message");
//                systemMsg.setToId(chatMessage.getFromId());
//                systemMsg.setSendText("好友未上线，消息已保存，稍后会送达");
//                systemMsg.setSendTime(LocalDateTime.now());
//                String sysMsgJson = JSONObject.toJSONString(systemMsg);
//                session.sendMessage(new TextMessage(sysMsgJson));
//
//                // 持久化消息
//                Integer i = chatService.saveMessage(chatMessage);
//                chatMessage.setId(i +"split"+chatMessage.getId());
//                chatMessage.setSendTime(LocalDateTime.now());
//                WebSocketSession senderSession = userConnectionService.getSession(chatMessage.getFromId());
//                try {
//                        // 增加一个标记，表明这是一个消息回执，避��前端重复显示
//                        chatMessage.setType("message_receipt");
//                        senderSession.sendMessage(new TextMessage(JSONObject.toJSONString(chatMessage)));
//                } catch (IOException e) {
//                        e.printStackTrace();
//                }
//            }else {
//                String routingKey = RabbitConfig.getUserRoutingKey(chatMessage.getToId());
//                rabbitTemplate.convertAndSend(RabbitConfig.CHAT_EXCHANGE, routingKey, chatMessage);
//            }
//        } else {
//            // 群聊消息
//            String routingKey = RabbitConfig.getGroupRoutingKey(chatMessage.getToId());
//            rabbitTemplate.convertAndSend(RabbitConfig.CHAT_EXCHANGE, routingKey, chatMessage);
//        }
//    }
//
    private String extractUserId(WebSocketSession session) {
        // 从WebSocket session中提取用户ID
        return session.getPrincipal().getName();
    }
}
