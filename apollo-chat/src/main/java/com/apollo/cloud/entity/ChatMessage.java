package com.apollo.cloud.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/3/15 下午6:34
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessage  implements Serializable {
    private String id;

    private String type;

    private String fromId;

    private String toId;

    private String isGroup;

    private LocalDateTime sendTime;



    private String sendText;

    private String isRead;

    private String fileUrl;
    private String fileName;
    private Long fileSize;

//    public ChatMessage(String fromId, String sendText){
//        this.fromId = fromId;
//        this.sendText = sendText;
//        this.sendTime = LocalDateTime.now();
//    }
//    public ChatMessage(String fromId, String sendText, String toId ){
//        this.fromId = fromId;
//        this.sendText = sendText;
//        this.toId = toId;
//        this.sendTime = LocalDateTime.now();
//    }

}
