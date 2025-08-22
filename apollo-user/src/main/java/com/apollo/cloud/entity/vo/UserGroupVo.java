package com.apollo.cloud.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/3/16 下午1:48
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserGroupVo {
    private String ownerId;

    private String groupId;

    private String groupName;

    private String groupImg;

    private String groupIntroduction;
}
