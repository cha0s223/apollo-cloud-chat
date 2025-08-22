package com.apollo.cloud.service.Impl;

import com.alibaba.fastjson2.JSONObject;
import com.apollo.cloud.entity.*;
import com.apollo.cloud.mapper.ChatRecordMapper;
import com.apollo.cloud.mapper.GroupUserMapper;
import com.apollo.cloud.mapper.UserFriendMapper;
import com.apollo.cloud.service.ChatService;
import com.mybatisflex.core.query.QueryChain;
import com.mybatisflex.core.query.QueryWrapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.apollo.cloud.entity.table.ChatRecordTableDef.CHAT_RECORD;
import static com.apollo.cloud.entity.table.GroupUserTableDef.GROUP_USER;
import static com.apollo.cloud.entity.table.UserFriendTableDef.USER_FRIEND;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/4/9 下午3:14
 */
@Service
public class ChatServiceImpl implements ChatService {
    @Autowired
    private GroupUserMapper groupUserMapper;

    @Autowired
    private UserFriendMapper userFriendMapper;

    @Autowired
    private ChatRecordMapper chatRecordMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String GROUP_MEMBERS_ID_KEY = "group:members:info:id";
    private static final String PRIVATE_CHAT_HISTORY_KEY = "chat:history:private:";
    private static final String GROUP_CHAT_HISTORY_KEY = "chat:history:group:";
    private static final String USER_GROUPS_ID_KEY = "user:groups:id:";
    private static final String GROUP_MEMBERS_BASE_INFO_KEY = "group:members:info:base:";
    private final long CACHE_EXPIRATION = 7; // 缓存过期天数
    private final int DEFAULT_BATCH_SIZE = 500; // 默认批量加载大小


    @Override
    public List<String> getGroupUsers(String groupId) {
        String key = GROUP_MEMBERS_ID_KEY + groupId;

        // 尝试从缓存获取
        Set<Object> members = redisTemplate.opsForSet().members(key);
        if (members != null && !members.isEmpty()) {
            return members.stream()
                    .map(Object::toString)
                    .collect(Collectors.toList());
        }

        // 缓存未命中，从数据库查询
        List<String> memberIds = QueryChain.of(groupUserMapper)
                .select(GROUP_USER.USER_ID)
                .from(GROUP_USER)
                .where(GROUP_USER.GROUP_ID.eq(groupId)).listAs(String.class);
        return setRedisListStore(key, memberIds);
    }

    public void updateGroupMembers(String groupId, List<String> memberIds) {
        String key = GROUP_MEMBERS_ID_KEY + groupId;
        String key1 = GROUP_MEMBERS_BASE_INFO_KEY + groupId;
        // 清空旧的成员列表
        redisTemplate.opsForSet().remove(key);
        redisTemplate.delete(key1);
        // 添加新的成员列表
        if (memberIds != null && !memberIds.isEmpty()) {
            memberIds.forEach(id -> redisTemplate.opsForSet().add(key, id));
            redisTemplate.opsForList().leftPushAll(key, memberIds);
        }
        // 设置过期时间
        redisTemplate.expire(key, CACHE_EXPIRATION, TimeUnit.DAYS);
        redisTemplate.expire(key1, CACHE_EXPIRATION, TimeUnit.DAYS);

    }

    private List<String> setRedisListStore(String key, List<String> memberIds) {
        if (memberIds != null && !memberIds.isEmpty()) {
            // 存入缓存
            memberIds.forEach(id -> redisTemplate.opsForSet().add(key, id));
            redisTemplate.expire(key, CACHE_EXPIRATION, TimeUnit.HOURS);
            return memberIds;
        }else {
            // 如果没有成员，可能是新建的群组，直接返回空列表
            redisTemplate.opsForSet().add(key, new ArrayList<>());
            redisTemplate.expire(key, 30, TimeUnit.MINUTES);
            return List.of();
        }
    }

    @Override
    public List<String> findFriendIds(String onlyId) {
        List<UserFriendVo> userFriendVos = QueryChain.of(userFriendMapper)
                .select(USER_FRIEND.USER_ID, USER_FRIEND.FRIEND_ID)
                .from(USER_FRIEND)
                .where(USER_FRIEND.FRIEND_ID.eq(onlyId).or(USER_FRIEND.USER_ID.eq(onlyId))).listAs(UserFriendVo.class);
        List<String> friendIds = new ArrayList<>();
        for (UserFriendVo userFriendVo : userFriendVos) {
            if (userFriendVo.getUserId().equals(onlyId)) {
                friendIds.add(userFriendVo.getFriendId());
            }else {
                friendIds.add(userFriendVo.getUserId());
            }
        }
        return friendIds;
    }




    @Override
    public List<String> getUserAllGroups(String userId) {
        String key = USER_GROUPS_ID_KEY + userId;

        // 尝试从缓存获取
        Set<Object> groups = redisTemplate.opsForSet().members(key);
        if (groups != null && !groups.isEmpty()) {
            return groups.stream()
                    .map(Object::toString)
                    .collect(Collectors.toList());
        }

        QueryWrapper where = QueryWrapper.create()
                .select(GROUP_USER.USER_ID)
                .from(GROUP_USER)
                .where(GROUP_USER.USER_ID.eq(userId));
        List<String> groupsId=groupUserMapper.selectListByQueryAs(where, String.class);
        return setRedisListStore(key, groupsId);
    }

    @Override
    public List<ChatMessage> getPrivateChatHistory(String userId, String friendId, int page, int size) {
        // 构造缓存键（确保两人之间的对话使用同一个键，无论谁发送）
        String cacheKey = PRIVATE_CHAT_HISTORY_KEY +
                (userId.compareTo(friendId) < 0 ? userId + ":" + friendId : friendId + ":" + userId);
        String loadedMsgCountKey = cacheKey + ":loaded_count";
        String totalMsgCountKey = cacheKey + ":total_count";
        String noMoreDataKey = cacheKey + ":no_more_data";

        // 计算分页范围
        long start = (page - 1) * size;
        long end = start + size - 1;


        Boolean noMoreData = (Boolean) redisTemplate.opsForValue().get(noMoreDataKey);

        // 1. 检查缓存中已加载的消息数量
        Integer loadedCount = (Integer) redisTemplate.opsForValue().get(loadedMsgCountKey);
        loadedCount = loadedCount == null ? 0 : loadedCount;

        // 2. 如果缓存不存在或请求的范围超出已加载的记录，需要加载更多数据
        if ((noMoreData == null || !noMoreData) && (loadedCount == 0 || end >= loadedCount)) {
            // 2.1 首次加载时，查询总记录数
            if (loadedCount == 0) {
                Long total = QueryChain.of(chatRecordMapper)
                        .select(CHAT_RECORD.ID)
                        .from(CHAT_RECORD)
                        .where(CHAT_RECORD.IS_GROUP.eq("0")
                                .and(
                                        CHAT_RECORD.FROM_ID.eq(userId).and(CHAT_RECORD.TO_ID.eq(friendId))
                                                .or(CHAT_RECORD.FROM_ID.eq(friendId).and(CHAT_RECORD.TO_ID.eq(userId))))
                        )
                        .count();

                redisTemplate.opsForValue().set(totalMsgCountKey, total);
                redisTemplate.expire(totalMsgCountKey, 1, TimeUnit.HOURS);
            }

            // 2.2 计算本次需要加载的数据范围
            int batchSize = DEFAULT_BATCH_SIZE; // 每次加载500条
            int offset = loadedCount;

            // 2.3 从数据库加载一批消息
            List<ChatMessage> records = QueryChain.of(chatRecordMapper)
                    .select(CHAT_RECORD.ALL_COLUMNS)
                    .from(CHAT_RECORD)
                    .where(CHAT_RECORD.IS_GROUP.eq("0")
                            .and(
                                    CHAT_RECORD.FROM_ID.eq(userId).and(CHAT_RECORD.TO_ID.eq(friendId))
                                            .or(CHAT_RECORD.FROM_ID.eq(friendId).and(CHAT_RECORD.TO_ID.eq(userId))))
                    )
                    .orderBy(CHAT_RECORD.SEND_TIME, true)
                    .limit(offset, batchSize)
                    .listAs(ChatMessage.class);

            if (!records.isEmpty()) {

                // 2.4 添加到Redis缓存
                for (ChatMessage message : records) {
                    redisTemplate.opsForList().rightPush(cacheKey, JSONObject.toJSONString(message));
                }

                // 2.5 更新已加载消息数量
                redisTemplate.opsForValue().set(loadedMsgCountKey, loadedCount + records.size());

                // 2.6 设置过期时间
                redisTemplate.expire(cacheKey, CACHE_EXPIRATION, TimeUnit.DAYS);
                redisTemplate.expire(loadedMsgCountKey, CACHE_EXPIRATION, TimeUnit.DAYS);
                redisTemplate.opsForValue().set(noMoreDataKey, true);
                redisTemplate.expire(noMoreDataKey, CACHE_EXPIRATION, TimeUnit.DAYS);
            }
        }

        // 3. 从缓存获取请求的分页数据
        List<Object> cachedMessages = redisTemplate.opsForList().range(cacheKey, start, end);

        if (cachedMessages != null && !cachedMessages.isEmpty()) {
            return cachedMessages.stream()
                    .map(obj -> JSONObject.parseObject(obj.toString(), ChatMessage.class))
                    .collect(Collectors.toList());
        }

        return new ArrayList<>();

    }

    @Override
    public List<ChatMessage> getGroupChatHistory(String groupId, int page, int size) {
        String cacheKey = GROUP_CHAT_HISTORY_KEY + groupId;
        String loadedMsgCountKey = cacheKey + ":loaded_count";
        String totalMsgCountKey = cacheKey + ":total_count";
        String noMoreDataKey = cacheKey + ":no_more_data";

        // 计算分页范围
        long start = (page - 1) * size;
        long end = start + size - 1;

        System.out.println("start = " + start + ", end = " + end);

        // 检查是否已确认没有更多数据
        Boolean noMoreData = (Boolean) redisTemplate.opsForValue().get(noMoreDataKey);

        // 1. 检查缓存中已加载的消息数量
        Integer loadedCount = (Integer) redisTemplate.opsForValue().get(loadedMsgCountKey);
        loadedCount = loadedCount == null ? 0 : loadedCount;

        // 2. 只有在(没有确认无更多数据)且(缓存不存在或请求超出已加载范围)时，才加载更多
        if ((noMoreData == null || !noMoreData) && (loadedCount == 0 || end >= loadedCount)) {
            // 2.1 首次加载时，查询总记录数
            if (loadedCount == 0) {
                Long total = QueryChain.of(chatRecordMapper)
                        .select(CHAT_RECORD.ID)
                        .from(CHAT_RECORD)
                        .where(CHAT_RECORD.IS_GROUP.eq("1")
                                .and(CHAT_RECORD.TO_ID.eq(groupId)))
                        .count();

                redisTemplate.opsForValue().set(totalMsgCountKey, total);
                redisTemplate.expire(totalMsgCountKey, 1, TimeUnit.HOURS);
            }

            // 2.2 计算本次需要加载的数据范围
            int batchSize = DEFAULT_BATCH_SIZE; // 每次加载500条
            int offset = loadedCount;

            // 2.3 从数据库加载一批消息
            List<ChatMessage> records = QueryChain.of(chatRecordMapper)
                    .select(CHAT_RECORD.ALL_COLUMNS)
                    .from(CHAT_RECORD)
                    .where(CHAT_RECORD.IS_GROUP.eq("1")
                            .and(CHAT_RECORD.TO_ID.eq(groupId)))
                    .orderBy(CHAT_RECORD.SEND_TIME, true)
                    .limit(offset, batchSize)
                    .listAs(ChatMessage.class);

            if (!records.isEmpty()) {
                // 2.4 添加到Redis缓存
                for (ChatMessage message : records) {
                    redisTemplate.opsForList().rightPush(cacheKey, JSONObject.toJSONString(message));
                }

                // 2.5 更新已加载消息数量
                redisTemplate.opsForValue().set(loadedMsgCountKey, loadedCount + records.size());

                // 2.6 设置过期时间
                redisTemplate.expire(cacheKey, CACHE_EXPIRATION, TimeUnit.DAYS);
                redisTemplate.expire(loadedMsgCountKey, CACHE_EXPIRATION, TimeUnit.DAYS);
            } else {
                // 2.7 标记没有更多数据
                redisTemplate.opsForValue().set(noMoreDataKey, true);
                redisTemplate.expire(noMoreDataKey, CACHE_EXPIRATION, TimeUnit.DAYS);
            }
        }

        // 3. 从缓存获取请求的分页数据
        List<Object> cachedMessages = redisTemplate.opsForList().range(cacheKey, start, end);

        if (cachedMessages != null && !cachedMessages.isEmpty()) {
            return cachedMessages.stream()
                    .map(obj -> JSONObject.parseObject(obj.toString(), ChatMessage.class))
                    .collect(Collectors.toList());
        }

        return new ArrayList<>();
    }

    @Override
    public void updateUserInfo(UserInfo userOldInfo,UserDetail userDetail, UserInfo userInfo) {
        if (!userOldInfo.getOnlyId().equals(userInfo.getOnlyId())) {
            List<String>  userAllGroups=getUserAllGroups(userOldInfo.getOnlyId());
            for (String groupId : userAllGroups) {
                List<String> groupUsers = getGroupUsers(groupId);
                if (groupUsers != null && groupUsers.contains(userOldInfo.getOnlyId())) {
                    // 更新缓存
                    redisTemplate.opsForSet().remove(GROUP_MEMBERS_ID_KEY + groupId, userOldInfo.getOnlyId());
                    redisTemplate.opsForSet().add(GROUP_MEMBERS_ID_KEY + groupId, userInfo.getOnlyId());
                }
            }
            // 更新用户的群组缓存
            List<String> groups = Objects.requireNonNull(redisTemplate.opsForSet().members(USER_GROUPS_ID_KEY + userInfo.getOnlyId())).stream()
                    .map(Object::toString)
                    .toList();
            redisTemplate.delete(GROUP_MEMBERS_ID_KEY + userInfo.getOnlyId());
            redisTemplate.opsForSet().add(USER_GROUPS_ID_KEY + userInfo.getOnlyId(), groups.isEmpty() ?null:groups);
            redisTemplate.expire(USER_GROUPS_ID_KEY + userInfo.getOnlyId(),1, TimeUnit.HOURS);
        }

    }


    // 记录转消息对象的辅助方法
    private ChatMessage convertToMessage(ChatRecord record) {
        ChatMessage message = new ChatMessage();
        BeanUtils.copyProperties(record, message);
        return message;
    }

    // 在保存消息时同时更新缓存
    @Override
    public Integer saveMessage(ChatMessage chatMessage) {
        // 已有数据库保存代码
        ChatRecord chatRecord = new ChatRecord(
                null,
                chatMessage.getFromId(),
                chatMessage.getIsGroup(),
                chatMessage.getToId(),
                chatMessage.getSendTime(),
                chatMessage.getSendText(),
                chatMessage.getIsRead(),
                chatMessage.getFileUrl(),
                chatMessage.getFileUrl(),
                chatMessage.getFileSize()
        );
        chatRecordMapper.insert(chatRecord);
        // 更新缓存
        String cacheKey;
        if ("0".equals(chatMessage.getIsGroup())) {
            // 私聊消息
            String userId = chatMessage.getFromId();
            String friendId = chatMessage.getToId();
            cacheKey = PRIVATE_CHAT_HISTORY_KEY +
                    (userId.compareTo(friendId) < 0 ? userId + ":" + friendId : friendId + ":" + userId);
        } else {
            // 群聊消息
            cacheKey = GROUP_CHAT_HISTORY_KEY + chatMessage.getToId();
        }

        // 将新消息添加到缓存
        redisTemplate.opsForList().leftPush(cacheKey, JSONObject.toJSONString(chatMessage));
        // 保持缓存大小适中，只保留最近的1000条
        redisTemplate.opsForList().trim(cacheKey, 0, 999);
        redisTemplate.expire(cacheKey, CACHE_EXPIRATION, TimeUnit.DAYS);
        return chatRecord.getId();
    }

}
