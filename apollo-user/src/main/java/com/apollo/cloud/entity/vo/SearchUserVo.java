package com.apollo.cloud.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/3/28 下午2:18
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SearchUserVo {
    private String onlyId;
    private String nickName;
    private String sex;
    private String userImg;
}
