package com.apollo.cloud.entity.dao;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/4/11 下午1:48
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserFriendDao {
    private String onlyId;
    private String nickName;
    private String userImg;
}
