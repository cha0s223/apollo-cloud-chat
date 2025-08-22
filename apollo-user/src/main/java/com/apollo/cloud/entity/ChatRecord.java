package com.apollo.cloud.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import java.io.Serializable;
import java.time.LocalDateTime;

import java.io.Serial;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 *  实体类。
 *
 * @author chaos
 * @since 2025-05-04
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("chat_record")
public class ChatRecord implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id(keyType = KeyType.Auto)
    private Integer id;

    private String fromId;

    private String isGroup;

    private String toId;

    private LocalDateTime sendTime;

    private String sendText;

    private String isRead;

    private String fileUrl;

    private String fileName;

    private Long fileSize;

}
