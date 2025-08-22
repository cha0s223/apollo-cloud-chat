package com.apollo.cloud.entity.dao;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/4/3 下午2:53
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GroupConfirmDao {
    private Integer id;
    private String userId;
    private String applyId;

    private String status;

    private LocalDateTime applyTime;
}
