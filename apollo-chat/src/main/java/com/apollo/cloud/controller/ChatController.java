package com.apollo.cloud.controller;

import com.apollo.cloud.entity.ChatMessage;
import com.apollo.cloud.entity.FileVo;
import com.apollo.cloud.entity.dao.GroupChatHistoryDao;
import com.apollo.cloud.entity.dao.PrivateChatHistoryDao;
import com.apollo.cloud.resp.Result;
import com.apollo.cloud.resp.ReturnCodeEnum;
import com.apollo.cloud.service.ChatService;
import com.apollo.cloud.utils.JWTUtils;
import com.apollo.cloud.utils.UpPhotoNameUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.system.ApplicationHome;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.Principal;
import java.util.List;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/3/26 上午10:48
 */
@RestController
@RequestMapping("/chat")
public class ChatController {
    ApplicationHome applicationHome = new ApplicationHome(this.getClass());
    //            String pre = applicationHome.getDir().getParentFile().getParentFile().getParentFile().getAbsolutePath() + "\\apollo-chat\\src\\assets\\avatar\\";
    final String uploadDir = applicationHome.getDir().getParentFile().getParentFile().getParentFile().getParentFile().getAbsolutePath()+"\\src\\assets\\file\\";

    @Autowired
    private HttpServletRequest request;

    @Autowired
    private ChatService chatService;

    @PostMapping("/history/private")
    public Result<List<ChatMessage>> getPrivateChatHistory(
//            @PathVariable String friendId,
//            @RequestParam(defaultValue = "1") int page,
//            @RequestParam(defaultValue = "20") int size,
            @RequestBody PrivateChatHistoryDao privateChatHistoryDao) {
        String token = request.getHeader("token");
        String userId= JWTUtils.verifyToken(token).get("onlyId").asString();
        List<ChatMessage> messages = chatService.getPrivateChatHistory(
                userId,
                privateChatHistoryDao.getFriendId(),
                privateChatHistoryDao.getPage(),
                privateChatHistoryDao.getSize());
        return Result.success(messages);
    }

    @PostMapping("/history/group")
    public Result<List<ChatMessage>> getGroupChatHistory(
            @RequestBody GroupChatHistoryDao groupChatHistoryDao) {
        List<ChatMessage> messages = chatService.getGroupChatHistory(
                groupChatHistoryDao.getGroupId(),
                groupChatHistoryDao.getPage(),
                groupChatHistoryDao.getSize());
        return Result.success(messages);
    }

    @PostMapping("/upload")
    public Result<FileVo> uploadFile(@RequestParam("file") MultipartFile file,String onlyId) throws Exception {
        if (file.isEmpty()) {
            return Result.fail(ReturnCodeEnum.NO_FILE_UPLOAD.getCode(),ReturnCodeEnum.NO_FILE_UPLOAD.getMessage());
        }
        Files.createDirectories(Paths.get(uploadDir));
        String fileName = file.getOriginalFilename();
        String fileUrl = UpPhotoNameUtils.getPhotoName("file", fileName);
        Long fileSize = file.getSize();
        Path filePath = Paths.get(uploadDir, fileUrl);
        Files.write(filePath, file.getBytes());
        // 返回访问路径，实际应构建完整 URL
        return Result.success(new FileVo(fileUrl,fileName,fileSize));
    }

}
