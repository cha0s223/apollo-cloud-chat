package com.apollo.cloud.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/3/30 下午4:06
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserFriendVo {
    private String onlyId;
    private String nickName;
    private String userImg;
}
