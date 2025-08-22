<template>
  <el-col :span="6">
    <el-skeleton :rows="10" animated v-if="chatListLoading" />
    <el-card style="height: 100%;padding: 0px;" shadow="never" body-style="padding: 0px;" v-else>
      <el-row>
        <el-col :span="19">
          <el-input v-model="searchInput" placeholder="搜索好友" :prefix-icon="Search" clearable />
        </el-col>
        <el-col :span="2">
          <el-dropdown @command="handleCommand">
            <span>
              <el-button :icon="Plus" style="width: 100%;" />
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="a">添加好友/群</el-dropdown-item>
                <el-dropdown-item command="b">创建群聊</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </el-col>
      </el-row>
      <el-scrollbar height="100%">
        <el-menu :default-active="currentIndex" style="width: 100%;" @select="handleSelect">
          <el-menu-item v-for="i in myGroupList" :key="i.groupId" :index=i style="padding-left: 5px;">
            <el-icon>
              <ChatDotSquare />
            </el-icon>
            <span>{{ i.groupName }}</span>
          </el-menu-item>
          <el-menu-item v-for="i in myFriendList" :key="i.onlyId" :index="i" style="padding-left: 5px;">
            <el-icon v-if="!i.userImg">
              <Avatar />
            </el-icon>
            <img v-else style="width: 50px;position: relative;right: 11px;" :src="store.staticImgUrl + i.userImg"
              alt="好友头像" />
            <span>{{ i.nickName }}</span>
          </el-menu-item>
        </el-menu>
      </el-scrollbar>
    </el-card>
  </el-col>
  <el-col :span="17">
    <ChatArea :group-id="currentGroupId" :group-name="currentGroupName" :group-user="currentGroupUser"
      :friendId="currentFriendId" :friendNickName="currentFriendNickName" :friendAvatar="currentFriendAvatar" />
  </el-col>
  <el-dialog v-model="addFriendOrGroupDialogVisible" width="80%" style="max-width: 600px;height: 50%;" center>
    <template #header="{ titleId }">
      <AddFriendOrGroup :id="titleId" :my-friend-list="myFriendList" :my-group-list="myGroupList" />
    </template>
  </el-dialog>
  <el-dialog v-model="createGroupDialogVisible" width="90%"   style="max-width: 1000px;height: 83%; max-height: 550px;" center>
    <template #header="{ titleId }">
      <CreateGroup :id="titleId" :my-friend-list="myFriendList" @handle-close-dialog="handleCloseGroup"/>
    </template>
  </el-dialog>
</template>
<script lang="ts" setup>
import { Avatar, ChatDotSquare } from '@element-plus/icons-vue';
import { ref, watchEffect } from 'vue';
import { Search, Plus } from '@element-plus/icons-vue';
import { useUserDataStore } from '@/stores/userData';
import { getUserFriends, getUserGroups } from '@/api/user/user';
import ChatArea from '@/components/chat/ChatArea.vue'
import AddFriendOrGroup from '../user/AddFriendOrGroup.vue';
import CreateGroup from '../user/CreateGroup.vue';

const chatListLoading = ref(true);
const userBaseInfo = ref<UserBaseInfo>();
const myFriendList = ref<UserFriend[]>();
const myGroupList = ref<UserGroupVo[]>();
const currentGroupId = ref<string>();
const currentGroupName = ref<string>();
const currentGroupUser = ref<UserBaseInfo[]>();
const store = useUserDataStore();
const info = store.get();
const currentIndex = ref<UserFriend | UserGroupVo>();
const currentFriendId = ref<string>();
const currentFriendNickName = ref<string>();
const currentFriendAvatar = ref<string>();
const searchInput = ref('');
const addFriendOrGroupDialogVisible = ref(false);
const createGroupDialogVisible = ref(false);
// const props= defineProps({
//   friendList: Array<UserFriend>,
//   chatListLoading: Boolean
// });

watchEffect(() => {
  if (info && info.onlyId) {
    userBaseInfo.value = info;
    getUserFriends(info.onlyId).then((res) => {
      myFriendList.value = res.data;
    });
    getUserGroups(info.onlyId).then((res) => {
      myGroupList.value = res.data;
      chatListLoading.value = false;
    });
  }
});

// const friendList =computed<UserFriend[]>(()=>{
//     return props.friendList;
// });
const handleSelect = (key: UserFriend | UserGroupVo) => {
  if ("groupId" in key) {
    // key 为 UserGroupVo 类型
    currentGroupId.value = key.groupId.toString();
    currentGroupName.value = key.groupName;
    currentFriendId.value = null;
    currentFriendNickName.value = null;
    currentFriendAvatar.value = null;
    // currentIndex.value={
    //   ownerId: myGroupList.value.find(i=>i.groupId==key.groupId.toString()).ownerId,
    //   groupId:currentGroupId.value,
    //   groupName: currentGroupName.value,
    //   groupUser: currentGroupUser.value
    // }
  } else if ("onlyId" in key) {
    // key 为 UserFriend 类型
    currentFriendId.value = key.onlyId;
    currentFriendNickName.value = key.nickName;
    currentFriendAvatar.value = key.userImg;
    currentGroupId.value = null;
    currentGroupName.value = null;
    currentGroupUser.value = null;
    // currentIndex.value={
    //   onlyId: currentFriendId.value,
    //   nickName: currentFriendNickName.value,
    //   userImg: currentFriendAvatar.value
    // }
  }
  // if(typeof key ==  typeof(UserGroupVo)){
  //   currentIndex.value=key;
  //   currentFriendId.value=null;
  //   currentFriendNickName.value=null;
  //   currentFriendAvatar.value=null;
  // }else if(key instanceof "UserFriend"){
  //   currentFriendId.value=key.friendId.toString();
  //   currentFriendNickName.value=key.friendBaseInfoVo.nickName;
  //   currentFriendAvatar.value=key.friendBaseInfoVo.userImg;
  // }
};

const handleCommand = (command: string | number | object) => {
  if (command === 'a') {
    addFriendOrGroupDialogVisible.value = true;
  } else if (command === 'b') {
    createGroupDialogVisible.value = true;
  }
}

const handleCloseGroup = () => {
  createGroupDialogVisible.value = false;
  getUserGroups(info.onlyId).then((res) => {
      myGroupList.value = res.data;
      chatListLoading.value = false;
  });
}
</script>