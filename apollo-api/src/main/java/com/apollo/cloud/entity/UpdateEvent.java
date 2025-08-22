package com.apollo.cloud.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/5/5 00:31
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateEvent<T> implements Serializable {
    private static final long serialVersionUID = 1L;

    private String updateUserId; // 更新用户的ID
    private UpdateType type; // 更新类型枚举
    private T payload; // 携带的数据 (例如，更新后的用户信息，被移除的用户ID)
    private Map<String, Object> additionalInfo; // 其他附加信息

    public enum UpdateType {
        USER_INFO_UPDATED, // 用户信息更新
        FRIEND_ADDED,      // 添加好友
        FRIEND_REMOVED,    // 删除好友
        GROUP_CREATED,     // 创建群组
        GROUP_JOINED,      // 加入群组
        GROUP_MEMBER_LEFT,        // 离开群组 (自己离开)
        GROUP_MEMBER_ADDED,// 群成员被添加
        GROUP_MEMBER_REMOVED, // 群成员被移除
        GROUP_DISBANDED,   // 群组解散
        APPLY_STATUS_CHANGED // 申请状态变更
        // 可以根据需要添加更多类型
    }
}
