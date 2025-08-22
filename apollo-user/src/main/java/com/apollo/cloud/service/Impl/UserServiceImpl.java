package com.apollo.cloud.service.Impl;

import com.apollo.cloud.config.RabbitConfig;
import com.apollo.cloud.entity.*;
import com.apollo.cloud.entity.dao.*;
import com.apollo.cloud.entity.table.*;
import com.apollo.cloud.entity.vo.*;
import com.apollo.cloud.mapper.*;
import com.apollo.cloud.service.UserService;
import com.apollo.cloud.utils.JWTUtils;
import com.auth0.jwt.interfaces.Claim;
import com.mybatisflex.core.query.QueryChain;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.update.UpdateChain;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.apollo.cloud.entity.table.ApplyTableDef.APPLY;
import static com.apollo.cloud.entity.table.GroupInfoTableDef.GROUP_INFO;
import static com.apollo.cloud.entity.table.GroupUserTableDef.GROUP_USER;
import static com.apollo.cloud.entity.table.UserDetailTableDef.USER_DETAIL;
import static com.apollo.cloud.entity.table.UserFriendTableDef.USER_FRIEND;
import static com.apollo.cloud.entity.table.UserInfoTableDef.USER_INFO;


/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/3/8 下午7:44
 */
@Service
@Slf4j
public class UserServiceImpl implements UserService {

    private static final String USER_FRIENDS_INFO_KEY = "user:friends:info:";
    private static final String USER_FRIENDS_DETAIL_KEY = "user:friends:detail:";
    private static final String USER_GROUPS_DETAIL_KEY = "user:groups:detail";
    private static final String USER_APPLY_KEY = "user:apply:";
    private static final String GROUP_MEMBERS_BASE_INFO_KEY = "group:members:info:base:";

    @Autowired
    private UserInfoMapper userInfoMapper;

    @Autowired
    private UserDetailMapper userDetailMapper;

    @Autowired
    private UserFriendMapper userFriendMapper;

    @Autowired
    private GroupInfoMapper groupInfoMapper;

    @Autowired
    private GroupUserMapper groupUserMapper;

    @Autowired
    private ApplyMapper applyMapper;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    public UserBaseInfoVo getUserBaseInfo(String token) {
        Map<String, Claim> map = JWTUtils.verifyToken(token);
        String account = map.get("account").asString();
        UserBaseInfoVo userBaseInfoVo = QueryChain.of(userInfoMapper)
                .select(
                        USER_INFO.ID,
                        USER_INFO.ONLY_ID,
                        USER_INFO.NICK_NAME,
                        USER_DETAIL.USER_IMG)
                .from(USER_DETAIL.as("ud"))
                .leftJoin(USER_INFO).as("ui")
                .on(USER_DETAIL.USER_ID.eq(USER_INFO.ID))
                .where(USER_DETAIL.ACCOUNT.eq(account)).oneAs(UserBaseInfoVo.class);
        if (userBaseInfoVo != null) {
            System.out.println(userBaseInfoVo);
        }
        return userBaseInfoVo;
    }

    @Override
    public UserAllInfoVo getUserAllInfo(Integer id) {

        UserInfoVo userInfoVo = QueryChain.of(userInfoMapper)
                .select(USER_INFO.ALL_COLUMNS)
                .from(USER_INFO)
                .where(USER_INFO.ID.eq(id)).oneAs(UserInfoVo.class);
        UserDetailVo userDetailVo = QueryChain.of(userDetailMapper)
                .select(USER_DETAIL.ALL_COLUMNS)
                .from(USER_DETAIL)
                .where(USER_DETAIL.USER_ID.eq(id)).oneAs(UserDetailVo.class);
        userDetailVo.setPassword("********");

        return new UserAllInfoVo(
                userInfoVo.getId(),
                userInfoVo.getOnlyId(),
                userInfoVo.getNickName(),
                userInfoVo.getBirthday(),
                userInfoVo.getSex(),
                userDetailVo.getAccount(),
                userDetailVo.getPassword(),
                userDetailVo.getPhone(),
                userDetailVo.getEmail(),
                userDetailVo.getUserImg()
        );
    }

    @Override
    @Transactional
    public Integer updateUserAllInfo(UserAllInfoDao userAllInfoDao) {
        if (userAllInfoDao== null) {
            return 0;
        }
        UserDetail userDetail = new UserDetail(
                null,
                userAllInfoDao.getAccount(),
                userAllInfoDao.getPassword(),
                userAllInfoDao.getId(),
                userAllInfoDao.getPhone(),
                userAllInfoDao.getEmail(),
                userAllInfoDao.getUserImg()
        );
        UserInfo userInfo = new UserInfo(
                userAllInfoDao.getId(),
                userAllInfoDao.getOnlyId(),
                userAllInfoDao.getNickName(),
                userAllInfoDao.getBirthday(),
                userAllInfoDao.getSex()
        );
        userDetail.setAccount(null);
        userDetail.setPassword(null);
        UserInfo userOldInfo = userInfoMapper.selectOneById(userAllInfoDao.getId());
        int i = userInfoMapper.update(userInfo);
        int i1 = UpdateChain.of(userDetailMapper)
                .set(USER_DETAIL.PHONE, userDetail.getPhone())
                .set(USER_DETAIL.EMAIL, userDetail.getEmail())
                .from(USER_DETAIL)
                .where(USER_DETAIL.USER_ID.eq(userDetail.getUserId())).update()
                ? 1 : 0;
        if (i1 > 0||i>0) {
            if (!userOldInfo.getOnlyId().equals(userInfo.getOnlyId())) {
                List<UserFriendVo> userFriend = getUserFriend(userOldInfo.getOnlyId());
                for (UserFriendVo userFriendVo : userFriend) {
                    String key = USER_FRIENDS_INFO_KEY + userFriendVo.getOnlyId();
                    redisTemplate.delete(key+userFriendVo.getOnlyId());
                    getUserFriend(userFriendVo.getOnlyId());
                }
            }
            if (!userOldInfo.getNickName().equals(userInfo.getNickName())){
                List<UserFriendVo> userFriend = getUserFriend(userOldInfo.getOnlyId());
                for (UserFriendVo userFriendVo : userFriend) {
                    String key = USER_FRIENDS_INFO_KEY + userFriendVo.getOnlyId();
                    List<UserFriendVo> range = new ArrayList<>(redisTemplate.opsForList().range(key, 0, -1)
                            .stream()
                            .map(obj -> (UserFriendVo) obj)
                            .toList());
                    range.replaceAll(userFriendVo1 -> {
                        if (userFriendVo1.getOnlyId().equals(userOldInfo.getOnlyId())){
                            userFriendVo1.setNickName(userInfo.getNickName());
                        }
                        return userFriendVo1;
                    });
                    redisTemplate.delete(key);
                    redisTemplate.opsForList().leftPushAll(key, range);
                }
                List<UserGroupVo> userGroup = getUserGroup(userOldInfo.getOnlyId());
                for (UserGroupVo userGroupVo : userGroup) {
                    String key = GROUP_MEMBERS_BASE_INFO_KEY+ userGroupVo.getGroupId();
                    List<UserBaseInfoVo> range = new ArrayList<>(redisTemplate.opsForList().range(key, 0, -1)
                            .stream()
                            .map(obj -> (UserBaseInfoVo) obj)
                            .toList());
                    range.replaceAll(userBaseInfoVo -> {
                        if (userBaseInfoVo.getOnlyId().equals(userOldInfo.getOnlyId())){
                            userBaseInfoVo.setNickName(userInfo.getNickName());
                        }
                        return userBaseInfoVo;
                    });
                    redisTemplate.delete(key);
                    redisTemplate.opsForList().leftPushAll(key, range);
                    redisTemplate.expire(key, 1, TimeUnit.HOURS);
                }
            }
            String key = USER_FRIENDS_DETAIL_KEY + userOldInfo.getOnlyId();
            UserFriendDetailVo userFriendDetailVo = (UserFriendDetailVo) redisTemplate.opsForValue().get(key);
            redisTemplate.delete(key);
            userFriendDetailVo.setBirthday(userInfo.getBirthday());
            userFriendDetailVo.setSex(userInfo.getSex());
            userFriendDetailVo.setEmail(userDetail.getEmail());
            userFriendDetailVo.setPhone(userDetail.getPhone());
            redisTemplate.opsForValue().set(key, userFriendDetailVo);
            redisTemplate.expire(key, 1, TimeUnit.HOURS);
            rabbitTemplate.convertAndSend(RabbitConfig.UPDATE_EXCHANGE, RabbitConfig.UPDATE_ROUTING_KEY,
                    new UpdateEvent<>(
                            userInfo.getOnlyId(),
                            UpdateEvent.UpdateType.USER_INFO_UPDATED,
                            userInfo,
                            Map.of("userOldInfo",userOldInfo,
                                    "userInfo", userInfo,
                                    "userDetail", userDetail)
                    ));
        }
        return i + i1;
    }

    @Override
    public Boolean uploadUserImg(String fileName, Integer id) {
        return UpdateChain.of(userDetailMapper)
                .set(USER_DETAIL.USER_IMG, fileName)
                .from(USER_DETAIL)
                .where(USER_DETAIL.USER_ID.eq(id))
                .update();
    }

    @Override
    public List<UserGroupVo> getUserGroup(String onlyId) {
        String key = USER_GROUPS_DETAIL_KEY + onlyId;

        // 尝试从缓存获取
        List<Object> groups = redisTemplate.opsForList().range(key,0,-1);
        if (groups != null && !groups.isEmpty()) {
            return groups.stream()
                    .map(obj-> (UserGroupVo)obj)
                    .collect(Collectors.toList());
        }
        List<UserGroupVo> userGroupVos = QueryChain.of(groupUserMapper)
                .select(GROUP_INFO.ALL_COLUMNS)
                .from(GROUP_INFO.as("gi"))
                .leftJoin(GROUP_USER).as("gs").on(GROUP_INFO.GROUP_ID.eq(GROUP_USER.GROUP_ID))
                .where(GROUP_USER.USER_ID.eq(onlyId)).listAs(UserGroupVo.class);
        setRedisListStore(key, userGroupVos);
        return userGroupVos;
    }

    @Override
    public List<UserApplyVo> getUserApply(String onlyId) {
        String key = USER_APPLY_KEY + onlyId;
        List<Object> applyList = redisTemplate.opsForList().range(key,0,-1);
        if (applyList != null && !applyList.isEmpty()) {
            return applyList.stream()
                    .map(obj-> (UserApplyVo)obj)
                    .collect(Collectors.toList());
        }
        List<UserApplyVo> userApplyVos = QueryChain.of(applyMapper)
                .select(APPLY.ALL_COLUMNS)
                .from(APPLY)
                .where(APPLY.USER_ID.eq(onlyId).or(APPLY.APPLY_ID.eq(onlyId))).and(APPLY.IS_GROUP.eq("0")).listAs(UserApplyVo.class);
        setRedisListStore(key, userApplyVos);
        return userApplyVos;
    }

    @Override
    public Integer confirmUserApply(Apply apply) {
        UserFriend userFriend = new UserFriend(
                null,
                apply.getUserId(),
                apply.getApplyId(),
                apply.getApplyTime(),
                null
        );
        int i1 = applyMapper.update(apply);
        if (apply.getStatus().equals("agree")) {
            i1 += userFriendMapper.insert(userFriend);
            // 发送消息到RabbitMQ
            rabbitTemplate.convertAndSend(RabbitConfig.UPDATE_EXCHANGE, RabbitConfig.UPDATE_ROUTING_KEY,
                    new UpdateEvent<>(
                            apply.getApplyId(),
                            UpdateEvent.UpdateType.FRIEND_ADDED,
                            userFriend,
                            Map.of("userId", apply.getUserId())
                    ));
        }
        return i1;
    }

    @Override
    public Integer insertUserApply(ApplyDao applyDao) {
        Apply apply = new Apply(
                null,
                applyDao.getUserId(),
                applyDao.getApplyId(),
                "0",
                "waiting",
                LocalDateTime.now()
        );
        return applyMapper.insert(apply);
    }

    @Override
    public List<SearchUserVo> getSearchUsers(Integer id, String keyword) {
        return QueryChain.of(userInfoMapper)
                .select(USER_INFO.ONLY_ID, USER_INFO.NICK_NAME, USER_INFO.SEX, USER_DETAIL.USER_IMG)
                .from(USER_INFO.as("ui"))
                .leftJoin(USER_DETAIL).as("ud")
                .on(USER_DETAIL.USER_ID.eq(USER_INFO.ID))
                .where(USER_INFO.ONLY_ID.eq(keyword).or(USER_INFO.NICK_NAME.like(keyword)))
                .and(USER_INFO.ID.ne(id))
                .listAs(SearchUserVo.class);
    }

    @Override
    public boolean isAlreadyFriend(String userId, String applyId) {
        long i = QueryChain.of(userFriendMapper)
                .select(USER_FRIEND.USER_ID, USER_FRIEND.FRIEND_ID)
                .from(USER_FRIEND.as("uf"))
                .where(
                        USER_FRIEND.USER_ID.eq(userId).and(USER_FRIEND.FRIEND_ID.eq(applyId)))
                .or(USER_FRIEND.USER_ID.eq(applyId).and(USER_FRIEND.FRIEND_ID.eq(userId))).count();
        return i > 0;
    }

    @Override
    public boolean isAlreadyApply(String userId, String applyId,String isGroup) {
        long count = QueryChain.of(applyMapper)
                .select(APPLY.ALL_COLUMNS)
                .from(APPLY)
                .where(APPLY.USER_ID.eq(userId).and(APPLY.IS_GROUP.eq(isGroup)).and(APPLY.APPLY_ID.eq(applyId)).and(APPLY.STATUS.eq("waiting"))).count();
        return count > 0;
    }

    @Override
    public List<UserFriendVo> getUserSelectFriend(UserSelectKeywordDao userSelectKeywordDao) {

        UserDetailTableDef ud= USER_DETAIL.as("ud");
        UserFriendTableDef uf= USER_FRIEND.as("uf");
        UserInfoTableDef ui= USER_INFO.as("ui");
        QueryWrapper queryWrapper = new QueryWrapper()
                .select(ui.ONLY_ID, ui.NICK_NAME, ud.USER_IMG)
                .from(uf)
                .join(ui).on(
                        (uf.USER_ID.eq(userSelectKeywordDao.getOnlyId()).and(
                                ui.ONLY_ID.eq(uf.FRIEND_ID)
                        ))
                                .or(
                                     uf.FRIEND_ID.eq(userSelectKeywordDao.getOnlyId()).and(
                                             ui.ONLY_ID.eq(uf.USER_ID)
                                     )
                                )
                ).leftJoin(ud).on(ud.USER_ID.eq(ui.ID))
                .where(ui.ONLY_ID.eq(userSelectKeywordDao.getKeyword()).or(ui.NICK_NAME.like(userSelectKeywordDao.getKeyword())));
        return userFriendMapper.selectListByQueryAs(queryWrapper, UserFriendVo.class);
    }

    @Override
    public UserFriendDetailVo getUserFriendDetail(String onlyId) {
        String key= USER_FRIENDS_DETAIL_KEY+onlyId;
        Object friendDetail = redisTemplate.opsForValue().get(key);
        if (friendDetail != null) {
            return (UserFriendDetailVo) friendDetail;
        }
        UserFriendDetailVo userFriendDetailVo = QueryChain.of(userInfoMapper)
                .select(
                        USER_INFO.NICK_NAME,
                        USER_DETAIL.USER_IMG,
                        USER_INFO.BIRTHDAY,
                        USER_INFO.SEX,
                        USER_DETAIL.PHONE,
                        USER_DETAIL.EMAIL)
                .from(USER_DETAIL.as("ud"))
                .leftJoin(USER_INFO).as("ui")
                .on(USER_DETAIL.USER_ID.eq(USER_INFO.ID))
                .where(USER_INFO.ONLY_ID.eq(onlyId)).oneAs(UserFriendDetailVo.class);
        if (userFriendDetailVo != null) {
            redisTemplate.opsForValue().set(key, userFriendDetailVo);
            redisTemplate.expire(key, 1, TimeUnit.HOURS);
        }else {
            redisTemplate.opsForValue().size(key);
            redisTemplate.expire(key, 30, TimeUnit.MINUTES);
        }
        return userFriendDetailVo;
    }

    @Override
    public List<UserApplyVo> getGroupApply(String onlyId) {
        return QueryChain.of(applyMapper)
                .select(APPLY.ALL_COLUMNS)
                .from(APPLY)
                .join(GROUP_INFO).on(APPLY.APPLY_ID.eq(GROUP_INFO.GROUP_ID))
                .where(APPLY.USER_ID.eq(onlyId).or(GROUP_INFO.OWNER_ID.eq(onlyId)))
                .listAs(UserApplyVo.class);
    }

    @Override
    public List<SearchGroupVo> getSearchGroups(String keyword) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.where(GROUP_INFO.GROUP_ID.eq(keyword).or(GROUP_INFO.GROUP_NAME.like(keyword)));
        return groupInfoMapper.selectListByQueryAs(queryWrapper, SearchGroupVo.class);
    }

    @Override
    public boolean isAlreadyInGroup(String userId, String applyId) {
        QueryWrapper queryWrapper = QueryWrapper.create()
                .where(GROUP_USER.USER_ID.eq(userId).and(GROUP_USER.GROUP_ID.eq(applyId)));
        long count = groupInfoMapper.selectListByQueryAs(queryWrapper,GroupUser.class).size();
        return count > 0;
    }

    @Override
    public Integer insertGroupApply(ApplyGroupDao applyGroupDao) {

        Apply apply = new Apply(
                null,
                applyGroupDao.getUserOnlyId(),
                "1",
                applyGroupDao.getApplyId(),
                "waiting",
                LocalDateTime.now()
        );
        return applyMapper.insert(apply);
    }

    @Override
    public Integer confirmGroupApply(String confirmId,GroupConfirmDao groupConfirmDao) {
        Apply apply=new Apply(
                groupConfirmDao.getId(),
                groupConfirmDao.getUserId(),
                "1",
                groupConfirmDao.getApplyId(),
                groupConfirmDao.getStatus(),
                groupConfirmDao.getApplyTime()
        );
        int i=applyMapper.update(apply);
        if (apply.getStatus().equals("agree")){
            String groupId = QueryChain.of(groupInfoMapper)
                    .select(GROUP_INFO.GROUP_ID)
                    .from(GROUP_INFO)
                    .where(GROUP_INFO.GROUP_ID.eq(groupConfirmDao.getApplyId()).and(GROUP_INFO.OWNER_ID.eq(confirmId))).oneAs(String.class);
            if (groupId!=null)
            {
                GroupUser groupUser=new GroupUser(
                        null,
                        groupId,
                        groupConfirmDao.getUserId(),
                        null,
                        null
                );
                i += groupUserMapper.insert(groupUser);
                rabbitTemplate.convertAndSend(RabbitConfig.UPDATE_EXCHANGE,RabbitConfig.UPDATE_ROUTING_KEY,
                        new UpdateEvent<>(
                                groupConfirmDao.getUserId(),
                                UpdateEvent.UpdateType.GROUP_MEMBER_ADDED,
                                groupUser,
                                Map.of("groupId", groupId)
                        ));
            }else {
                return -1;
            }
        }
        return i;
    }

    @Override
    public List<UserBaseInfoVo> getGroupUserBaseInfoList(String groupId) {
        String key = GROUP_MEMBERS_BASE_INFO_KEY + groupId;
        List<Object> members = redisTemplate.opsForList().range(key,0,-1);
        if (members != null && !members.isEmpty()) {
            List<UserBaseInfoVo> collect = members.stream()
                    .map(obj -> (UserBaseInfoVo) obj)
                    .collect(Collectors.toList());
            System.out.println(collect);
            return collect;
        }
        UserDetailTableDef ud= USER_DETAIL.as("ud");
        UserInfoTableDef ui= USER_INFO.as("ui");
        GroupUserTableDef gu= GROUP_USER.as("gu");
        List<UserBaseInfoVo> userBaseInfoVos = QueryChain.of(userInfoMapper)
                .select(ui.ONLY_ID, ui.NICK_NAME, ud.USER_IMG)
                .from(gu)
                .join(ui).on(gu.USER_ID.eq(ui.ONLY_ID))
                .leftJoin(ud).on(ud.USER_ID.eq(ui.ID))
                .where(gu.GROUP_ID.eq(groupId)).listAs(UserBaseInfoVo.class);
        setRedisListStore(key,userBaseInfoVos);
        return userBaseInfoVos==null?List.of():userBaseInfoVos;
    }

    @Override
    public Integer createUserGroup(UserGroupDao userGroupDao) {
        int count=0;
        GroupInfo groupInfo=new GroupInfo(
                null,
                userGroupDao.getOwnerId(),
                userGroupDao.getGroupId(),
                userGroupDao.getGroupName(),
                userGroupDao.getGroupImg(),
                userGroupDao.getGroupIntroduction()
        );
        count +=groupInfoMapper.insert(groupInfo);
        for (UserFriendDao userFriendDao:userGroupDao.getGroupUser()){
            GroupUser groupUser=new GroupUser(
                    null,
                    userGroupDao.getGroupId(),
                    userFriendDao.getOnlyId(),
                    null,
                    userFriendDao.getNickName()
            );
            count+=groupUserMapper.insert(groupUser);
        }
        rabbitTemplate.convertAndSend(RabbitConfig.UPDATE_EXCHANGE,RabbitConfig.UPDATE_ROUTING_KEY,new UpdateEvent<>(
                groupInfo.getGroupId(),
                UpdateEvent.UpdateType.GROUP_CREATED,
                groupInfo,
                Map.of("groupId", groupInfo.getGroupId(),
                        "ownerId",groupInfo.getGroupName(),
                        "groupName",groupInfo.getGroupName())
        ));
        return count;
    }

    @Override
    public boolean isUserApply(String confirmUserId, Integer id) {
        QueryWrapper queryWrapper =QueryWrapper.create()
                .where(APPLY.ID.eq(id).and(APPLY.APPLY_ID.eq(confirmUserId)));
        return applyMapper.selectOneByQueryAs(queryWrapper,Apply.class) != null;
    }

    @Override
    public String disbandUserGroup(String groupId, String confirmUserId) {
        GroupInfo groupInfo = QueryChain.of(groupInfoMapper)
                .select(GROUP_INFO.ALL_COLUMNS)
                .from(GROUP_INFO)
                .where(GROUP_INFO.GROUP_ID.eq(groupId)).oneAs(GroupInfo.class);
        if (groupInfo==null) {
            return "群组不存在";
        }else if (groupInfo.getOwnerId()!=null && groupInfo.getOwnerId().equals(confirmUserId)){
            int i = groupInfoMapper.deleteById(groupInfo.getId());
            if (i>0){
                rabbitTemplate.convertAndSend(RabbitConfig.UPDATE_EXCHANGE,RabbitConfig.UPDATE_ROUTING_KEY,
                        new UpdateEvent<>(
                                groupId,
                                UpdateEvent.UpdateType.GROUP_DISBANDED,
                                groupId,
                                Map.of("groupId", groupId)
                        ));
                return "解散群组成功";
            }else {
                return "解散群组失败";
            }
        }else {
            return "你不是群主，无法解散群组";
        }
    }

    @Override
    public String removeUserFriend(String confirmUserId, String friendId) {
        UserFriend userFriend = QueryChain.of(userFriendMapper)
                .select(USER_FRIEND.ALL_COLUMNS)
                .from(USER_FRIEND)
                .where(USER_FRIEND.USER_ID.eq(confirmUserId).and(USER_FRIEND.FRIEND_ID.eq(friendId)))
                .or(USER_FRIEND.USER_ID.eq(friendId).and(USER_FRIEND.FRIEND_ID.eq(confirmUserId))).oneAs(UserFriend.class);
        if (userFriend==null){
            return "好友关系不存在";
        }
        int i = userFriendMapper.deleteById(userFriend.getId());
        if (i>0){
            // 删除聊天记录
            rabbitTemplate.convertAndSend(RabbitConfig.UPDATE_EXCHANGE,RabbitConfig.UPDATE_ROUTING_KEY,new UpdateEvent<>(
                    confirmUserId,
                    UpdateEvent.UpdateType.FRIEND_REMOVED,
                    userFriend,
                    Map.of("confirmUserId", confirmUserId,
                            "friendId", friendId)
            ));
            return "删除好友成功";
        }else {
            return "删除好友失败";
        }
    }

    @Override
    public String removeUserFromMyGroup(RemoveUserFromGroupDao removeUserFromGroupDao, String confirmUserId) {
        GroupUser groupUser = QueryChain.of(groupUserMapper)
                .select(GROUP_USER.ALL_COLUMNS)
                .from(GROUP_USER)
                .where(GROUP_USER.GROUP_ID.eq(removeUserFromGroupDao.getGroupId()).and(GROUP_USER.USER_ID.eq(removeUserFromGroupDao.getUserId())))
                .oneAs(GroupUser.class);
        if (groupUser==null){
            return "用户不在群组内";
        }
        GroupInfo groupInfo = QueryChain.of(groupInfoMapper)
                .select(GROUP_INFO.ALL_COLUMNS)
                .from(GROUP_INFO)
                .where(GROUP_INFO.GROUP_ID.eq(removeUserFromGroupDao.getGroupId())).oneAs(GroupInfo.class);
        if (groupInfo==null){
            return "群组不存在";
        }
        if (groupInfo.getOwnerId()!=null && groupInfo.getOwnerId().equals(confirmUserId)){
            if (!removeUserFromGroupDao.getUserId().equals(groupInfo.getGroupId()))
            {
                int i = groupUserMapper.deleteById(groupUser.getId());
                if (i > 0) {

                    rabbitTemplate.convertAndSend(RabbitConfig.UPDATE_EXCHANGE,RabbitConfig.UPDATE_ROUTING_KEY,
                            new UpdateEvent<>(
                                    removeUserFromGroupDao.getUserId(),
                                    UpdateEvent.UpdateType.GROUP_MEMBER_REMOVED,
                                    groupUser,
                                    Map.of("groupId", groupInfo.getGroupId(),
                                            "groupName", groupInfo.getGroupName(),
                                            "ownerId",groupInfo.getOwnerId())
                            ));
                    return "删除用户成功";
                } else {
                    return "删除用户失败";
                }
            }else {
                return "不能删除群主";
            }
        }else {
            return "你不是群主，无法删除用户";
        }
    }

    @Override
    public String leaveUserGroup(String confirmUserId, String groupId) {
        QueryWrapper queryWrapper = QueryWrapper.create()
                .where(GROUP_INFO.GROUP_ID.eq(groupId));
        GroupInfo groupInfo=groupInfoMapper.selectOneByQuery(queryWrapper);
        if (groupInfo==null){
            return "群聊不存在";
        }
        QueryWrapper queryWrapper1 = QueryWrapper.create()
                .where(GROUP_USER.USER_ID.eq(confirmUserId).and(GROUP_USER.GROUP_ID.eq(groupId)));
        GroupUser groupUser=groupUserMapper.selectOneByQuery(queryWrapper1);
        if (groupUser==null){
            return "用户不在群组内";
        }
        if (groupInfo.getOwnerId()!=null && groupInfo.getOwnerId().equals(confirmUserId)){
            return "群组不能离开群聊";
        }
        int i = groupUserMapper.deleteByQuery(queryWrapper1);
        if (i > 0) {
            rabbitTemplate.convertAndSend(RabbitConfig.UPDATE_EXCHANGE,RabbitConfig.UPDATE_ROUTING_KEY,new UpdateEvent<>(
                    confirmUserId,
                    UpdateEvent.UpdateType.GROUP_MEMBER_LEFT,
                    groupUser,
                    Map.of("groupId",groupId,
                            "memberId",confirmUserId)
            ));
            return "退出群聊成功";
        }else {
            return "退出群聊失败";
        }
    }


    @Override
    public List<UserFriendVo> getUserFriend(String onlyId) {
        String key= USER_FRIENDS_INFO_KEY +onlyId;
        // 尝试从缓存获取
        List<Object> members = redisTemplate.opsForList().range(key,0,-1);
        if (members != null && !members.isEmpty()) {
            return members.stream()
                    .map(obj-> (UserFriendVo)obj)
                    .collect(Collectors.toList());
        }

        UserDetailTableDef ud= USER_DETAIL.as("ud");
        UserFriendTableDef uf= USER_FRIEND.as("uf");
        UserInfoTableDef ui= USER_INFO.as("ui");
        QueryWrapper queryWrapper = new QueryWrapper()
                .select(ui.ONLY_ID, ui.NICK_NAME, ud.USER_IMG)
                .from(uf)
                .join(ui).on(
                        (uf.USER_ID.eq(onlyId).and(
                                ui.ONLY_ID.eq(uf.FRIEND_ID)
                        ))
                                .or(
                                        uf.FRIEND_ID.eq(onlyId).and(
                                                ui.ONLY_ID.eq(uf.USER_ID)
                                        )
                                )
                ).leftJoin(ud).on(ud.USER_ID.eq(ui.ID));
        List<UserFriendVo> userFriendVos = userFriendMapper.selectListByQueryAs(queryWrapper, UserFriendVo.class);
        setRedisListStore(key, userFriendVos);
        return userFriendVos==null?List.of():userFriendVos;
    }

    private void setRedisListStore(String key, List<?> memberList) {
        redisTemplate.delete(key);
        if (memberList != null && !memberList.isEmpty()) {
            // 存入缓存
            List<Object> objectList = new ArrayList<>(memberList);
            redisTemplate.opsForList().leftPushAll(key, objectList);
//            memberList.forEach(id -> redisTemplate.opsForSet().add(key, id));
            redisTemplate.expire(key, 1, TimeUnit.HOURS);
        }else {
            // 如果没有成员，可能是新建的群组，直接返回空列表
            redisTemplate.opsForList().size(key);
            redisTemplate.expire(key, 30, TimeUnit.MINUTES);
        }
    }

}
