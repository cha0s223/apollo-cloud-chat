package com.apollo.cloud.entity.dao;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/3/30 下午2:23
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserSelectKeywordDao {
    private String onlyId;
    private String keyword;
}
