package com.apollo.cloud.service;

import com.apollo.cloud.entity.ChatMessage;
import com.apollo.cloud.entity.UserDetail;
import com.apollo.cloud.entity.UserInfo;

import java.util.List;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/4/9 下午3:13
 */
public interface ChatService {

    List<String> getGroupUsers(String groupId);

    List<String> findFriendIds(String onlyId);

    Integer saveMessage(ChatMessage chatMessage);

    List<String> getUserAllGroups(String userId);

    void updateGroupMembers(String groupId, List<String> userIds);

    List<ChatMessage> getPrivateChatHistory(String userId, String friendId, int page, int size);

    List<ChatMessage> getGroupChatHistory(String groupId, int page, int size);

    void updateUserInfo(UserInfo userOldInfo,UserDetail userDetail, UserInfo userInfo);

}
