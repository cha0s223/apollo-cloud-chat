package com.apollo.cloud.entity.dao;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/3/13 下午7:56
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UploadImgDao {
    private Integer id;
    private MultipartFile file;
}
