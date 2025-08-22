package com.apollo.cloud.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/3/11 下午2:13
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserBaseInfoVo {
    private String nickName;
    private String onlyId;
    private Integer id;
    private String userImg;
}
