package com.apollo.cloud.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/3/26 上午11:16
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileVo {
    private String fileUrl;
    private String fileName;
    private Long fileSize;
}
