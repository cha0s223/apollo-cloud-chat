package com.apollo.cloud.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/4/9 下午3:25
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserFriendVo {
    private String userId;
    private String friendId;
}
