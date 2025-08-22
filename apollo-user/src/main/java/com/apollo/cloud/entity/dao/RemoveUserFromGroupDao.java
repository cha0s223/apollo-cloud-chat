package com.apollo.cloud.entity.dao;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/5/4 14:32
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoveUserFromGroupDao {
    private String userId;
    private String groupId;
}
