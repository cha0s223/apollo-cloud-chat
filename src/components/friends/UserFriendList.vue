<template>
<el-col :span="7">
    <el-tabs v-model="activeName" class="demo-tabs" @tab-click="handleTabClick" stretch="false">
    <el-tab-pane label="朋友" name="friends">
        <el-row>
            <el-col :span="17">
            <el-input v-model="searchUserKeyword" placeholder="请输入好友昵称" :prefix-icon="Search" clearable />
            </el-col>
            <el-col :span="4">
            <el-button type="primary" @click="handleSelectUser">搜索</el-button>
            </el-col>
        </el-row>
        <el-divider />

        <el-menu :default-active="indexFriend" style="width: 100%;" @select="handleFriendSelect">
          <el-menu-item v-for="i in myFriendList" :key="i.onlyId" :index=i style="padding-left: 5px;">
            <el-icon v-if="!i.userImg">
              <Avatar />
            </el-icon>
            <img v-else style="width: 50px;position: relative;right: 11px;"
              :src="userStore.staticImgUrl + i.userImg" alt="好友头像" />
              <p v-if="!searchUserKeyword">{{ `${i.nickName}(${i.onlyId})` }}</p>
              <el-text v-else  v-html="highlightText(`${i.nickName}(${i.onlyId})`)"></el-text>
          </el-menu-item>
          <el-menu-item index="newFriend" style="padding-left: 5px;">
            <el-icon>
              <Avatar />
            </el-icon>
            <span>新的朋友</span>
          </el-menu-item>
        </el-menu>
    </el-tab-pane>
    <el-tab-pane label="群聊" name="group">
      <el-menu :default-active="indexGroup" style="width: 100%;" @select="handleGroupSelect">
          <el-menu-item v-for="i in myGroupList" :key="i.groupId" :index=i style="padding-left: 5px;">
            <el-icon>
              <ChatDotSquare />
            </el-icon>
            <span>{{ i.groupName }}</span>
          </el-menu-item>
          <el-menu-item index="newGroup" style="padding-left: 5px;">
            <el-icon>
              <ChatDotRound />
            </el-icon>
            <span>群通知</span>
          </el-menu-item>
        </el-menu>
    </el-tab-pane>
  </el-tabs>
</el-col>
<el-col :span="16">
<FriendInfo :selectFriend="currentFriendIndex" :selectGroup="currentGroupIndex"/>
</el-col>
</template>
<script lang="ts" setup>
import { getUserFriends, getUserGroups, getUserSelectFriend } from '@/api/user/user';
import { useUserDataStore } from '@/stores/userData';
import { Avatar,Search } from '@element-plus/icons-vue';
import { ElMessage, TabsPaneContext } from 'element-plus';
import { ChatDotSquare,ChatDotRound } from '@element-plus/icons-vue';
import { ref, watch } from 'vue';
import FriendInfo from './FriendInfo.vue';

const activeName = ref('friends');
const searchUserKeyword = ref('');
const currentTabs=ref<TabsPaneContext>()
const userStore= useUserDataStore();
const currentFriendIndex=ref<UserFriend|string>()
const currentGroupIndex=ref<UserGroupVo|string>()
const myFriendList=ref<UserFriend[]>([])
const myGroupList=ref<UserGroupVo[]>([])
const indexFriend=ref()
const indexGroup=ref()

const handleTabClick = (tab: TabsPaneContext, event: Event) => {
  currentTabs.value=tab
  if (tab.paneName=== 'friends') {
    currentGroupIndex.value = null; // 清空群聊选择
    getFriendListData()
    console.log('User tab clicked');
  } else if (tab.paneName === 'group') {
    currentFriendIndex.value = null; // 清空好友选择
    getGroupListData()
    console.log('Config tab clicked');
  } else{
    console.log('Unknown tab clicked');
  }
}

watch(searchUserKeyword, (newVal) => {
  if (!newVal) {
    getFriendListData()
  }
  searchUserKeyword.value=newVal
})
const getFriendListData=()=>{
  getUserFriends(userStore.get().onlyId).then(res=>{
    
    myFriendList.value=res.data
  })
}
getFriendListData();
const getGroupListData=()=>{
  getUserGroups(userStore.get().onlyId).then(res=>{
    myGroupList.value=res.data;
  })
}
const highlightText = (text: string) => {
  if (!searchUserKeyword.value) return text;
  const reg = new RegExp(`(${searchUserKeyword.value})`, 'gi');
  return text.replace(reg, `<span style="color: red">$1</span>`);
};
const handleSelectUser = () => {
    if (!searchUserKeyword.value) {
        ElMessage.error('请输入搜索内容');
        return;
    }
    getUserSelectFriend({
        onlyId: userStore.get().onlyId,
        keyword: searchUserKeyword.value
    }).then(res => {
      myFriendList.value=res.data;
      console.log('搜索结果:', res.data);
    })
}

const handleFriendSelect = (friend: UserFriend|string) => {
  currentFriendIndex.value = friend;
  console.log('当前选中好友:', friend);
}
const handleGroupSelect = (group: UserGroupVo|string) => {
  currentGroupIndex.value = group;
  console.log('当前选中群聊:', group);
}

</script>