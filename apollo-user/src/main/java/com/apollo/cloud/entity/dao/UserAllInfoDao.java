package com.apollo.cloud.entity.dao;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Date;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/3/13 上午11:33
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserAllInfoDao {
    private Integer id;

    private String onlyId;

    private String nickName;

    private Date birthday;

    private String sex;

    private String account;

    private String password;

    private String phone;

    private String email;

    private String userImg;
}
