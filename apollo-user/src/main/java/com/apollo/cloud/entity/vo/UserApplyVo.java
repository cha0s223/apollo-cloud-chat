package com.apollo.cloud.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/3/27 下午1:12
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserApplyVo {

    private String id;

    private String userId;

    private String applyId;

    private String status;

    private LocalDateTime applyTime;
}
