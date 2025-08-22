package com.apollo.cloud.server;

import com.alibaba.fastjson2.JSONObject;
import com.apollo.cloud.config.RabbitConfig;
import com.apollo.cloud.entity.ChatMessage;
import com.apollo.cloud.entity.UpdateEvent;
import com.apollo.cloud.entity.UserDetail;
import com.apollo.cloud.entity.UserInfo;
import com.apollo.cloud.service.ChatService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/3/25 上午11:15
 */
@Component
@Slf4j
@Data
public class ChatMessageListener {

//    // 存储用户与 WebSocketSession 的映射，实际项目中建议使用更健壮的存储方案
    public static Map<String, WebSocketSession> sessionMap = new ConcurrentHashMap<>();
//
//    @Autowired
//    private ChatService chatService;
//
//    @RabbitListener(queues = "chat.friend.queue")
//    public void receiveFriendMessage(String message) throws Exception {
//        ChatMessage chatMessage = JSONObject.parseObject(message, ChatMessage.class);
//        // 根据 chatMessage 的 toId 查找 WebSocketSession 并发送消息
//        WebSocketSession session = sessionMap.get(chatMessage.getToId());
//        if(session != null && session.isOpen()){
//            session.sendMessage(new TextMessage(message));
//        }
//    }
//
//    @RabbitListener(queues = "chat.group.queue")
//    public void receiveGroupMessage(String message) throws Exception {
//        ChatMessage chatMessage = JSONObject.parseObject(message, ChatMessage.class);
//        List<String> users=chatService.getGroupUsers(chatMessage.getToId());
//        for (String user: users){
//            WebSocketSession session = sessionMap.get(user);
//            if(session != null && session.isOpen()){
//                session.sendMessage(new TextMessage(message));
//            }
//        }
//    }
//
//    @RabbitListener(queues = "chat.store.queue")
//    public void storeChatMessage(String message)throws Exception {
//        ChatMessage chatMessage = JSONObject.parseObject(message, ChatMessage.class);
//
//    }

//     @Autowired
//     private UserConnectionService userConnectionService;

    @Autowired
    private ChatService chatService;

    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private UserConnectionService userConnectionService;



    // 定义回调接口
    /**
     * 监听所有用户队列的消息，统一模式
     */
    //"#{@dynamicQueues.getQueueNames()}"
    public void processMessage(Message message) throws IOException {
        // 从消息中提取目标用户ID
        String queueName = message.getMessageProperties().getConsumerQueue();
        String userId = extractUserIdFromQueueName(queueName);

        // 反序列化消息
        ChatMessage chatMessage = objectMapper.readValue(message.getBody(), ChatMessage.class);

        // 持久化消息并获取ID
//        Integer messageId = chatService.saveMessage(chatMessage);
//        chatMessage.setId(messageId.toString());
//        chatMessage.setSendTime(LocalDateTime.now());

        log.info("处理来自队列 {} 发送给用户 {} 的消息: {}", queueName, userId, chatMessage);

        // 发送消息到接收方WebSocket
        WebSocketSession receiverSession = userConnectionService.getSession(userId);
        if (receiverSession != null && receiverSession.isOpen()) {
            receiverSession.sendMessage(new TextMessage(JSONObject.toJSONString(chatMessage)));
        }

        // 发送消息回执到发送方WebSocket
//        WebSocketSession senderSession = userConnectionService.getSession(chatMessage.getFromId());
//        if (senderSession != null && senderSession.isOpen() && !chatMessage.getFromId().equals(userId)) {
//            senderSession.sendMessage(new TextMessage(JSONObject.toJSONString(chatMessage)));
//        }
    }

    @RabbitListener(queues = RabbitConfig.UPDATE_QUEUE)
    public void handleUpdateMessage(String message) throws IOException {


        // 反序列化消息
        UpdateEvent updateEvent = JSONObject.parseObject(message, UpdateEvent.class);
        // 处理更新消息
        log.info("处理更新消息: {}", updateEvent);
        // 获取更新类型
        UpdateEvent.UpdateType updateType = updateEvent.getType();
        String userId = updateEvent.getUpdateUserId();
        // 根据更新类型执行相应操作
        if (updateType.equals(UpdateEvent.UpdateType.GROUP_MEMBER_ADDED)){
            // 群成员被添加
            String groupId = updateEvent.getAdditionalInfo().get("groupId").toString();
            List<String> users = chatService.getGroupUsers(groupId);
            users.add(userId);
            chatService.updateGroupMembers(groupId, users);
        } else if (updateType.equals(UpdateEvent.UpdateType.GROUP_MEMBER_REMOVED)) {
            // 群成员被移除
            String groupId = updateEvent.getAdditionalInfo().get("groupId").toString();
            String groupName= updateEvent.getAdditionalInfo().get("groupName").toString();
            String ownerId = updateEvent.getAdditionalInfo().get("ownerId").toString();
            List<String> users = chatService.getGroupUsers(groupId);
            users.remove(userId);
            chatService.updateGroupMembers(groupId, users);
            ChatMessage chatMessage = new ChatMessage(
                    null,
                    "group_member_removed_message",
                    groupId,
                    null,
                    "1",
                    LocalDateTime.now(),
                    "你已被群组"+groupName+"群主"+ownerId+"移除出聊天",
                    "0",
                    null,
                    null,
                    null
            );
            WebSocketSession session = userConnectionService.getSession(userId);
            if (session != null && session.isOpen()) {
                // 发送群成员被移除消息
                chatMessage.setToId(userId);
                session.sendMessage(new TextMessage(JSONObject.toJSONString(chatMessage)));
            }

        } else if (updateType.equals(UpdateEvent.UpdateType.GROUP_DISBANDED)) {
            // 群组解散
            String groupId = updateEvent.getAdditionalInfo().get("groupId").toString();
            List<String> users = chatService.getGroupUsers(groupId);
            ChatMessage chatMessage = new ChatMessage(
                    null,
                    "group_disband_message",
                    groupId,
                    null,
                    "1",
                    LocalDateTime.now(),
                    "群组已解散",
                    "0",
                    null,
                    null,
                    null
            );
            for (String user : users) {
                WebSocketSession session = userConnectionService.getSession(user);
                if (session != null && session.isOpen()) {
                    // 发送群组解散消息
                    chatMessage.setToId(session.getId());
                    session.sendMessage(new TextMessage(JSONObject.toJSONString(chatMessage)));
                }
            }
        } else if (updateType.equals(UpdateEvent.UpdateType.USER_INFO_UPDATED)) {
            // 用户信息更新
            String updatedUserId = updateEvent.getUpdateUserId();
            UserInfo userOldInfo= (UserInfo) updateEvent.getAdditionalInfo().get("userOldInfo");
            UserDetail userDetail= (UserDetail) updateEvent.getAdditionalInfo().get("userDetail");
            UserInfo userInfo= (UserInfo) updateEvent.getAdditionalInfo().get("userInfo");
            // 更新用户信息
            chatService.updateUserInfo(userOldInfo,userDetail,userInfo);
        } else if (updateType.equals(UpdateEvent.UpdateType.GROUP_CREATED)) {
            String groupId = updateEvent.getAdditionalInfo().get("groupId").toString();
            List<String> groupUsers = chatService.getGroupUsers(groupId);
            ChatMessage chatMessage = new ChatMessage(
                    null,
                    "group_create_message",
                    groupId,
                    null,
                    "1",
                    LocalDateTime.now(),
                    "新群聊已被创建",
                    "0",
                    null,
                    null,
                    null
            );
            for(String groupUser : groupUsers){
                WebSocketSession session = userConnectionService.getSession(groupUser);
                if (session != null && session.isOpen()) {
                    chatMessage.setToId(session.getId());
                    session.sendMessage(new TextMessage(JSONObject.toJSONString(chatMessage)));
                }
            }
        } else if (UpdateEvent.UpdateType.FRIEND_REMOVED.equals(updateType)) {
            String friendId = updateEvent.getAdditionalInfo().get("friendId").toString();
            String confirmUserId = updateEvent.getAdditionalInfo().get("confirmUserId").toString();
            ChatMessage chatMessage = new ChatMessage(
                    null,
                    "friend_removed_message",
                    confirmUserId,
                    friendId,
                    "0",
                    LocalDateTime.now(),
                    "好友已被移除"+friendId,
                    "0",
                    null,
                    null,
                    null
            );
            WebSocketSession session = userConnectionService.getSession(friendId);
            if (session != null && session.isOpen()) {
                session.sendMessage(new TextMessage(JSONObject.toJSONString(chatMessage)));
            }
        } else if (UpdateEvent.UpdateType.GROUP_MEMBER_LEFT.equals(updateType)) {
            String groupId = updateEvent.getAdditionalInfo().get("groupId").toString();
            String memberId = updateEvent.getAdditionalInfo().get("memberId").toString();
            List<String> users = chatService.getGroupUsers(groupId);
            users.remove(memberId);
            chatService.updateGroupMembers(groupId, users);
            ChatMessage chatMessage = new ChatMessage(
                null,
                "group_member_left",
                groupId,
                null,
                "0",
                LocalDateTime.now(),
                "群聊"+groupId+"群成员"+memberId+"已离开",
                "0",
                null,
                null,
                null
            );
            for (String user : users) {
                WebSocketSession session = userConnectionService.getSession(user);
                if (session != null && session.isOpen()) {
                    chatMessage.setToId(session.getId());
                    session.sendMessage(new TextMessage(JSONObject.toJSONString(chatMessage)));
                }
            }

        }


    }

    private String extractUserIdFromQueueName(String queueName) {
        // 从队列名提取用户ID
        if (queueName.startsWith("better.queue.user.")) {
            return queueName.replace("better.queue.user.", "");
        }
        // 处理群组队列的情况
        if (queueName.startsWith("better.queue.group.")) {
            // 群组消息处理可能需要不同的逻辑
            return queueName.replace("better.queue.group.", "");
        }
        return "";
    }


}
