package com.apollo.cloud.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/3/31 上午11:28
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserFriendDetailVo {
    private String nickName;
    private String userImg;
    private Date birthday;
    private String sex;
    private String phone;
    private String email;
}
