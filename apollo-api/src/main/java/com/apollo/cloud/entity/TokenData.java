package com.apollo.cloud.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/4/23 13:05
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TokenData {
    private String account;

    private String password;

    private String userId;

    private String onlyId;
}
