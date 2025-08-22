package com.apollo.cloud.entity.dao;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/3/27 下午1:36
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserConfirmDao {
    private Integer id;
    private String userId;

    private String applyId;

    private String status;

    private LocalDateTime applyTime;
}
