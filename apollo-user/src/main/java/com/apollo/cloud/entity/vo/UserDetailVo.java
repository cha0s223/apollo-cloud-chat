package com.apollo.cloud.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/3/8 下午7:49
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDetailVo {
    private Integer id;

    private String account;

    private String password;

    private Integer userId;

    private String phone;

    private String email;

    private String userImg;
}
