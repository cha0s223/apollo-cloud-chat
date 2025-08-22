package com.apollo.cloud.entity.dao;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/4/3 下午2:06
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApplyGroupDao {
    private String userId;
    private String userOnlyId;
    private String applyId;
}
