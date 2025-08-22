package com.apollo.cloud.entity.dao;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/4/11 下午1:46
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserGroupDao {
    private String ownerId;
    private String groupId;
    private String groupName;
    private String groupImg;
    private String groupIntroduction;
    private List<UserFriendDao> groupUser;
}
