package com.apollo.cloud.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Date;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/3/8 下午7:42
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserInfoVo {
    private Integer id;

    private String onlyId;

    private String nickName;

    private Date birthday;

    private String sex;
}
