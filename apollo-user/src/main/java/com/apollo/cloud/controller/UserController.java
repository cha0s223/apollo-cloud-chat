package com.apollo.cloud.controller;

import com.apollo.cloud.entity.Apply;
import com.apollo.cloud.entity.dao.*;
import com.apollo.cloud.entity.vo.*;
import com.apollo.cloud.resp.Result;
import com.apollo.cloud.resp.ReturnCodeEnum;
import com.apollo.cloud.service.UserService;
import com.apollo.cloud.utils.JWTUtils;
import com.apollo.cloud.utils.UpPhotoNameUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.system.ApplicationHome;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/3/8 下午7:14
 */
@RestController
@RequestMapping("/user")
@Slf4j
public class UserController {



    @Autowired
    private UserService userService;

    @Autowired
    private HttpServletRequest request;

    @GetMapping("/getMyBaseInfo")
    public Result<UserBaseInfoVo> getUserBaseInfo() {
        String token = request.getHeader("token");
        UserBaseInfoVo userBaseInfoVo=userService.getUserBaseInfo(token);
        return userBaseInfoVo!=null
                ?Result.success(userBaseInfoVo)
                :Result.fail(ReturnCodeEnum.USER_INFO_INVALID.getCode(), ReturnCodeEnum.USER_INFO_INVALID.getMessage());
    }

    @GetMapping("/getMyFriends/{onlyId}")
    public Result<List<UserFriendVo>> getUserFriendList(@PathVariable String onlyId){
        List<UserFriendVo> userFriendVos=userService.getUserFriend(onlyId);
        return Result.success(userFriendVos);
    }

    @PostMapping("/getMySelectFriends")
    public Result<List<UserFriendVo>> getUserSelectFriendList(@RequestBody UserSelectKeywordDao userSelectKeywordDao){
        List<UserFriendVo> userFriendVos=userService.getUserSelectFriend(userSelectKeywordDao);
        return Result.success(userFriendVos);
    }
    @GetMapping("/getMyFriendsDetail/{onlyId}")
    public Result<UserFriendDetailVo> getUserFriendDetail(@PathVariable String onlyId){
        UserFriendDetailVo userFriendDetailVo=userService.getUserFriendDetail(onlyId);
        return Result.success(userFriendDetailVo);
    }

    @GetMapping("/getMyAllInfo/{id}")
    public Result<UserAllInfoVo> getUserAllInfo(@PathVariable Integer id){
        UserAllInfoVo userAllInfoVo=userService.getUserAllInfo(id);
        return Result.success(userAllInfoVo);
    }

    @GetMapping("/getMyGroups/{onlyId}")
    public Result<List<UserGroupVo>> getUserGroupList(@PathVariable String onlyId){
        List<UserGroupVo> userGroupVos=userService.getUserGroup(onlyId);
        return Result.success(userGroupVos);
    }

    @GetMapping("/getGroupUsersBaseInfo/{groupId}")
    public Result<List<UserBaseInfoVo>> getGroupUserBaseInfo(@PathVariable String groupId){
        List<UserBaseInfoVo> userBaseInfoVos=userService.getGroupUserBaseInfoList(groupId);
        return Result.success(userBaseInfoVos);
    }


    @GetMapping("/getMyApply/{onlyId}")
    public Result<List<UserApplyVo>> getUserApplyList(@PathVariable String onlyId){
        List<UserApplyVo> userApplyVos=userService.getUserApply(onlyId);
        return Result.success(userApplyVos);
    }

    @GetMapping("/getGroupApply/{onlyId}")
    public Result<List<UserApplyVo>> getGroupApplyList(@PathVariable String onlyId){
        List<UserApplyVo> userApplyVos=userService.getGroupApply(onlyId);
        return Result.success(userApplyVos);
    }



    @GetMapping("/searchUser/{id}/{keyword}")
    public Result<List<SearchUserVo>> searchUsers(@PathVariable Integer id,@PathVariable String keyword){
        List<SearchUserVo> searchUserVos=userService.getSearchUsers(id,keyword);
        return Result.success(searchUserVos);
    }


    @GetMapping("/searchGroup/{keyword}")
    public Result<List<SearchGroupVo>> searchGroups(@PathVariable String keyword){
        List<SearchGroupVo> searchGroupVos=userService.getSearchGroups(keyword);
        return Result.success(searchGroupVos);
    }

    @PostMapping("/addMyApply")
    public Result<Boolean> insertUserApply(@RequestBody ApplyDao applyDao){
        if (userService.isAlreadyApply(applyDao.getUserId(), applyDao.getApplyId(),"0")) {
            return Result.fail("","已经申请过了！请勿重新申请");
        }
        if (userService.isAlreadyFriend(applyDao.getUserId(), applyDao.getApplyId())){
            return Result.fail("","用户已经是好友了！");
        }
        Integer i=userService.insertUserApply(applyDao);

        return Result.success(i>0);
    }

    @PostMapping("/addGroupApply")
    public Result<Boolean> insertGroupApply(@RequestBody ApplyGroupDao applyGroupDao){
        if (userService.isAlreadyApply(applyGroupDao.getUserOnlyId(), applyGroupDao.getApplyId(),"1")) {
            return Result.fail("","已经申请过了！请勿重新申请");
        }
        if (userService.isAlreadyInGroup(applyGroupDao.getUserId(), applyGroupDao.getApplyId())){
            return Result.fail("","用户已经是在群里了！");
        }
        Integer i=userService.insertGroupApply(applyGroupDao);
        return Result.success(i>0);
    }

    @PutMapping("/confirmMyApply")
    @Transactional
    public Result<Integer> confirmUserApply(@RequestBody UserConfirmDao userConfirmDao){
        if (!userConfirmDao.getStatus().equals("agree")&&!userConfirmDao.getStatus().equals("refuse")){
            return Result.fail("","状态错误！");
        }
        String token = request.getHeader("token");
        String confirmUserId= JWTUtils.verifyToken(token).get("onlyId").asString();
        if (userService.isUserApply(confirmUserId, userConfirmDao.getId())){
            return Result.fail("","无法同意别人申请！");
        }
//        if (userConfirmDao.getConfirmOnlyId().equals(userConfirmDao.getUserId())){
//            return Result.fail("","申请方不能同意！");
//        }
        if (userService.isAlreadyFriend(userConfirmDao.getUserId(), userConfirmDao.getApplyId())){
            return Result.fail("","用户已经是好友了！");
        }
        Apply apply=new Apply(
                userConfirmDao.getId(),
                userConfirmDao.getUserId(),
                "0",
                userConfirmDao.getApplyId(),
                userConfirmDao.getStatus(),
                userConfirmDao.getApplyTime()
        );
        return Result.success(userService.confirmUserApply(apply));
    }

    @DeleteMapping("/removeMyFriend/{friendId}")
    public Result<String> removeUserFriend(@PathVariable String friendId){
        String token = request.getHeader("token");
        String confirmUserId= JWTUtils.verifyToken(token).get("onlyId").asString();
        String s=userService.removeUserFriend(confirmUserId,friendId);
        return Result.success(s);
    }

    @PutMapping("/confirmGroupApply")
    @Transactional
    public Result<Integer> confirmGroupApply(@RequestBody GroupConfirmDao groupConfirmDao){
        if (!groupConfirmDao.getStatus().equals("agree")&&!groupConfirmDao.getStatus().equals("refuse")){
            return Result.fail("","状态错误！");
        }
        String token = request.getHeader("token");
        String confirmUserId= JWTUtils.verifyToken(token).get("onlyId").asString();
        if (userService.isUserApply(confirmUserId, groupConfirmDao.getId())){
            return Result.fail("","无法同意别人申请！");
        }
        if (userService.isAlreadyInGroup(groupConfirmDao.getUserId(), groupConfirmDao.getApplyId())){
            return Result.fail("","用户已经是在群里了！");
        }
        Integer i = userService.confirmGroupApply(confirmUserId,groupConfirmDao);
        if (i==-1){
            return Result.fail("","不是群主无法同意请求！");
        }
        return Result.success(i);
    }

    @DeleteMapping("/leaveMyGroup/{groupId}")
    public Result<String> leaveUserGroup(@PathVariable String groupId){
        String token = request.getHeader("token");
        String confirmUserId= JWTUtils.verifyToken(token).get("onlyId").asString();
        String s= userService.leaveUserGroup(confirmUserId,groupId);
        return Result.success(s);
    }

    @DeleteMapping("/removeMyGroup")
    public Result<String> removeUserGroup(@RequestBody RemoveUserFromGroupDao removeUserFromGroupDao){
        String token = request.getHeader("token");
        String confirmUserId= JWTUtils.verifyToken(token).get("onlyId").asString();
        String s=userService.removeUserFromMyGroup(removeUserFromGroupDao,confirmUserId);
        return Result.success(s);
    }

    @PutMapping("/updateMyAllInfo")
    public Result<String> updateUserAllInfo(@RequestBody UserAllInfoDao userAllInfoDao){
        Integer i= userService.updateUserAllInfo(userAllInfoDao);
        return i==2
                ?Result.success("更新信息成功")
                :Result.fail(ReturnCodeEnum.RC999.getCode(), ReturnCodeEnum.RC999.getMessage());
    }

    @PostMapping("/createMyGroup")
    @Transactional
    public Result<Boolean> createUserGroup(@RequestBody UserGroupDao userGroupDao){
        Integer i=userService.createUserGroup(userGroupDao);
        return Result.success(userGroupDao.getGroupUser().size()+1==i);
    }


    @DeleteMapping("/disbandMyGroup/{groupId}")
    public Result<String> disbandUserGroup(@PathVariable String groupId){
        String token = request.getHeader("token");
        String confirmUserId= JWTUtils.verifyToken(token).get("onlyId").asString();
        String s=userService.disbandUserGroup(groupId,confirmUserId);
        return Result.success(s);
    }




    @PostMapping("/uploadImg")
    public Result<String> uploadUserAvatar(@RequestParam("file") MultipartFile file,Integer id){
        if (file.isEmpty()) {
            return Result.fail(ReturnCodeEnum.NO_FILE_UPLOAD.getCode(), ReturnCodeEnum.NO_FILE_UPLOAD.getMessage());
        }
        try {
            byte[] bytes = file.getBytes();
            String imageFileName = file.getOriginalFilename();
            String fileName = UpPhotoNameUtils.getPhotoName("img",imageFileName);
            ApplicationHome applicationHome = new ApplicationHome(this.getClass());
//            String pre = applicationHome.getDir().getParentFile().getParentFile().getParentFile().getAbsolutePath() + "\\apollo-user\\src\\assets\\avatar\\";
            String pre = applicationHome.getDir().getParentFile().getParentFile().getParentFile().getParentFile().getAbsolutePath()+"\\src\\assets\\avatar\\";
            Path path = Paths.get(pre + fileName);
            //“C:\\框架\\D4\\d4_pc_ui\\src\\assets\\images\\img\\”为本地目录
            Files.write(path, bytes);//写入文件
            Boolean b = userService.uploadUserImg(fileName, id);
            System.out.println(path);
            System.out.println(fileName+"\n");
            if (b) {
                return Result.success(fileName);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return Result.fail(ReturnCodeEnum.RC999.getCode(), ReturnCodeEnum.RC999.getMessage());
    }



}
