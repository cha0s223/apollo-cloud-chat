package com.apollo.cloud.entity.dao;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/3/3 下午6:36
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginDao {
    private String account;
    private String password;
}
