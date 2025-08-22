package com.apollo.cloud.entity.dao;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/4/23 13:48
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PrivateChatHistoryDao {
    private String friendId;
    private Integer page=1;
    private Integer size=10;
}
