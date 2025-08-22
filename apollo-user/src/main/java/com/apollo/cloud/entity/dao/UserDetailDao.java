package com.apollo.cloud.entity.dao;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/3/13 上午11:33
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDetailDao {

    private String account;

    private String password;

    private Integer userId;

    private String phone;

    private String email;

    private String userImg;
}
