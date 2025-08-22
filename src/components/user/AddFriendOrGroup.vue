<template>
    <el-tabs tab-position="left"  class="demo-tabs">
    <el-tab-pane label="添加好友">
        <el-row>
          <el-col :span="20">
            <el-input v-model="searchKeyword" placeholder="请输入对方的昵称或者唯一指定id" :prefix-icon="Search" clearable />
          </el-col>
          <el-col :span="4">
            <el-button type="primary" @click="handleUser">搜索</el-button>
          </el-col>
        </el-row>
        <el-divider />
        <el-scrollbar height="300px">
        
        <el-card shadow="never" body-style="padding:0px" style="width: 200px;float: left;height: 100px;" v-for="item in searchUserList" :key="item.onlyId" class="search-user-card">
          <el-row>
            <el-col :span="8">
              <el-avatar shape="square" :src="userStore.staticImgUrl+ item.userImg" 
                size="large" />
                <img src="../../assets/man.png" v-if="item.sex=='男'" style="width: 20px;height: 20px;"/>
                <img src="../../assets/female.png" v-else style="width: 20px;height: 20px;"/>
            </el-col>
            <el-col :span="16">
                <el-card shadow="never" body-style="padding: 0px;" style="border: 0px;width: 100px;">
                    <el-text v-html="highlightUserText(`${item.nickName}(${item.onlyId})`)"></el-text>
                </el-card>
                <el-button type="primary" disabled="true" v-if="userApplyList.find(i=>i.applyId==item.onlyId)?.status=='waiting'">等待同意</el-button>
                <el-button type="primary" @click="addFriend(item)"  v-else-if="userApplyList.find(i=>i.applyId==item.onlyId)?.status==`refuse`||friendList.filter(i=>i.onlyId==item.onlyId).length==0">添加好友</el-button>
                <!-- <el-button type="warning" disabled="true" v-else-if="userApplyList.find(i=>i.userId==item.onlyId)?.status==`refuse`">已拒绝</el-button> -->
                <el-button type="primary" disabled v-else>已添加</el-button>
            </el-col>
          </el-row>
        </el-card>
            </el-scrollbar>
    </el-tab-pane>
    <el-tab-pane label="添加群">
        <el-row>
          <el-col :span="20">
            <el-input v-model="searchGroup" placeholder="请输入群的名字或唯一指定id" :prefix-icon="Search" clearable />
          </el-col>
          <el-col :span="4">
            <el-button type="primary"  @click="handleGroup">搜索</el-button>
          </el-col>
        </el-row>
        <el-divider />
        <el-scrollbar height="300px">
        <el-card shadow="never" body-style="padding:0px" style="width: 200px;float: left;height: 100px;" v-for="item in searchGroupList" :key="item.groupId" class="search-user-card">
          <el-row>
            <el-col :span="8">
              <el-icon>
                <Avatar/>
              </el-icon>
            </el-col>
            <el-col :span="16">
                <el-card shadow="never" body-style="padding: 0px;" style="border: 0px;width: 100px;">
                    <el-text v-html="highlightGroupText(`${item.groupName}(${item.groupId})`)"></el-text>
                </el-card>
                <el-button type="primary" disabled="true" v-if="userApplyList.find(i=>i.applyId==item.groupId)?.status=='waiting'">等待同意</el-button>
                <el-button type="primary" @click="addGroup(item)"  v-else-if="userApplyList.find(i=>i.applyId==item.groupId)?.status==`refuse`||groupList.filter(i=>i.groupId==item.groupId).length==0">添加群</el-button>
                
                <el-button type="primary" disabled v-else>已添加</el-button>
            </el-col>
          </el-row>
        </el-card>
        </el-scrollbar>
    </el-tab-pane>
  </el-tabs>
</template>
<script lang="ts" setup>
import { addGroupApply, addUserApply, getGroupApply, getSearchGroup, getSearchUser, getUserApply } from '@/api/user/user';
import { useUserDataStore } from '@/stores/userData';
import { Search,Avatar } from '@element-plus/icons-vue';
import { ElMessage, ElScrollbar } from 'element-plus';
import { ref, watchEffect } from 'vue';


const searchKeyword = ref('');
const searchGroup = ref('');
const searchUserList = ref<SearchUserVo[]>([]);
const userStore = useUserDataStore();
const searchGroupList = ref<SearchGroupVo[]>([]);
const userApplyList = ref<UserApplyVo[]>([]);
const props=defineProps<{
    myFriendList:UserFriend[],
    myGroupList:UserGroupVo[],
}>();

const friendList=ref(props.myFriendList);
const groupList=ref(props.myGroupList);
watchEffect(()=>{
    friendList.value=props.myFriendList;
    groupList.value=props.myGroupList;
});
// 高亮关键词方法：将匹配的部分包装成红色
const highlightUserText = (text: string) => {
  if (!searchKeyword.value) return text;
  const reg = new RegExp(`(${searchKeyword.value})`, 'gi');
  return text.replace(reg, `<span style="color: red">$1</span>`);
};
const highlightGroupText = (text: string) => {
  if (!searchGroup.value) return text;
  const reg = new RegExp(`(${searchGroup.value})`, 'gi');
  return text.replace(reg, `<span style="color: red">$1</span>`);
};

getUserApply(userStore.get().onlyId).then((res) => {
    userApplyList.value = res.data;
});
const handleUser = () => {
    if (!searchKeyword.value) {
        ElMessage.error('请输入搜索内容');
        return;
    }
    getUserData();
}       
// const exampleList=[
//     {
//         onlyId:'13213fd',
//         nickName:'张三',
//         userImg:'https://zos.alipayobjects.com/rmsportal/ODTLcjxAfvqbxHnVXCYX.png',
//         sex:'男'
//     },
//     {
//         onlyId:'2eqeqeq',
//         nickName:'李四',
//         userImg:'https://zos.alipayobjects.com/rmsportal/ODTLcjxAfvqbxHnVXCYX.png',
//         sex:'女'
//     },
//     {
//         onlyId:'3eqweq',
//         nickName:'王五',
//         userImg:'https://zos.alipayobjects.com/rmsportal/ODTLcjxAfvqbxHnVXCYX.png',
//         sex:'女'
//     },
//     {
//         onlyId:'4eqweqwe',
//         nickName:'赵六',
//         userImg:'https://zos.alipayobjects.com/rmsportal/ODTLcjxAfvqbxHnVXCYX.png',
//         sex:'男'
//     }
// ];
const handleGroup = () => {
    if (!searchGroup.value) {
        ElMessage.error('请输入搜索内容');
        return;
    }
    getSearchGroup(searchGroup.value).then((res) => {
        searchGroupList.value = res.data;
        // searchUserList.value.push(...exampleList);
    });
    console.log(searchGroup.value);
}
const getUserData=()=>{
  getSearchUser(userStore.get().id,searchKeyword.value).then((res) => {
      searchUserList.value = res.data;
        // searchUserList.value.push(...exampleList);
  });
  getUserApply(userStore.get().onlyId).then((res) => {
    userApplyList.value = res.data;
  });
}
const getGroupData=()=>{
    getSearchGroup(searchGroup.value).then((res) => {
        searchGroupList.value = res.data;
    });
    getGroupApply(userStore.get().onlyId).then((res) => {
        userApplyList.value = res.data;
    });
}
const addFriend=(item:SearchUserVo)=>{
    const applyDao:ApplyDao={
        userId:userStore.get().onlyId,
        applyId:item.onlyId,
    }
    addUserApply(applyDao).then((res) => {
        if(res.code=='200'){
          ElMessage.success(`申请成功${item.nickName}`);
          // 重新获取用户数据
          getUserData();
        }else{
          ElMessage.error('申请失败');
        }
    });
}

const addGroup=(item:SearchGroupVo)=>{
    const applyGroupDao:ApplyGroupDao={
        userId:userStore.get().id,
        userOnlyId:userStore.get().onlyId,
        applyId:item.groupId,
    }
    addGroupApply(applyGroupDao).then((res) => {
        if(res.code=='200'){
          ElMessage.success(`申请成功${item.groupName}`);
          // 重新获取用户数据
          getGroupData();
        }else{
          ElMessage.error('申请失败');
        }
    });
}
</script>