package com.apollo.cloud.entity.dao;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/3/27 下午2:14
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApplyDao {
    private String userId;

    private String applyId;
}
