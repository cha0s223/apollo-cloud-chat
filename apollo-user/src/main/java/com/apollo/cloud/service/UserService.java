package com.apollo.cloud.service;

import com.apollo.cloud.entity.Apply;
import com.apollo.cloud.entity.dao.*;
import com.apollo.cloud.entity.vo.*;

import java.util.List;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/3/8 下午7:44
 */
public interface UserService {

    List<UserFriendVo> getUserFriend(String onlyId);

    UserBaseInfoVo getUserBaseInfo(String token);

    UserAllInfoVo getUserAllInfo(Integer id);

    Integer updateUserAllInfo(UserAllInfoDao userAllInfoDao);

    Boolean uploadUserImg(String fileName, Integer id);

    List<UserGroupVo> getUserGroup(String onlyId);

    List<UserApplyVo> getUserApply(String onlyId);

    Integer confirmUserApply(Apply apply);

    Integer insertUserApply(ApplyDao applyDao);

    List<SearchUserVo> getSearchUsers( Integer id,String keyword);
    boolean isAlreadyFriend(String userId, String applyId);
    boolean isAlreadyApply(String userId, String applyId,String isGroup);

    List<UserFriendVo> getUserSelectFriend(UserSelectKeywordDao userSelectKeywordDao);

    UserFriendDetailVo getUserFriendDetail(String onlyId);

    List<UserApplyVo> getGroupApply(String onlyId);

    List<SearchGroupVo> getSearchGroups(String keyword);

    boolean isAlreadyInGroup(String userId, String applyId);

    Integer insertGroupApply(ApplyGroupDao applyGroupDao);

    Integer confirmGroupApply(String confirmId,GroupConfirmDao groupConfirmDao);

    List<UserBaseInfoVo> getGroupUserBaseInfoList(String groupId);

    Integer createUserGroup(UserGroupDao userGroupDao);

    boolean isUserApply(String confirmUserId, Integer id);

    String disbandUserGroup(String groupId, String confirmUserId);

    String removeUserFriend(String confirmUserId, String friendId);

    String removeUserFromMyGroup(RemoveUserFromGroupDao removeUserFromGroupDao, String confirmUserId);

    String leaveUserGroup(String confirmUserId, String groupId);
}
