package com.apollo.cloud.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/4/3 下午1:43
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SearchGroupVo {
    private String ownerId;

    private String groupId;

    private String groupName;

    private String groupImg;

    private String groupIntroduction;
}
