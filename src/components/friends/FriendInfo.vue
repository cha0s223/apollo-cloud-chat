<template>
    <el-card v-if="currentFriend && typeof currentFriend != 'string'" class="box-card" style="height: 100%;width: 100%;"
        shadow="never" body-style="padding: 0px;">
        <el-row>
            <el-col :span="5">
                <el-image style="width: 100px; height: 100px" :src="userStore.staticImgUrl + currentFriend.userImg"
                    :zoom-rate="1.2" :max-scale="7" :min-scale="0.2" :preview-src-list="srcList" show-progress
                    fit="cover" />
            </el-col>
            <el-col :span="19">
                <h3>{{ currentFriend.nickName }}</h3>
                <p>{{ currentFriend.onlyId }}</p>
                <div v-if="currentFriendDetail != null">
                    <p>{{ formattedTime(currentFriendDetail.birthday) }}</p>
                    <img src="../../assets/man.png" v-if="currentFriendDetail.sex == '男'"
                        style="width: 20px;height: 20px;" />
                    <img src="../../assets/female.png" v-else style="width: 20px;height: 20px;" />
                    <p>{{ currentFriendDetail.phone }}</p>
                    <p>{{ currentFriendDetail.email }}</p>
                </div>
            </el-col>
        </el-row>
    </el-card>
    <el-card v-else-if="currentGroup && typeof currentGroup != 'string'" class="box-card" style="height: 100%;width: 100%;"
        shadow="never" body-style="padding: 0px;">
        <el-row>
            <el-col :span="4">
                <el-avatar v-if="currentGroup.groupImg" shape="square" size="large" :src="userStore.staticImgUrl+currentGroup.groupImg"/>
                <el-avatar v-else shape="square" size="large"  :src="'https://cube.elemecdn.com/9/c2/f0ee8a3c7c9638a54940382568c9dpng.png'" />
            </el-col>
            <el-col :span="20">
                <h3>{{ currentGroup.groupName }}</h3>
                <p>{{ currentGroup.groupId }}</p>
                <p>{{ currentGroup.groupIntroduction }}</p>
            </el-col>
        </el-row>
    </el-card>
    <el-card v-else-if="currentFriend&&currentFriend == 'newFriend'" shadow="never" body-style="padding: 0px;" >
        <el-table :data="currentUserApplyList" style="width: 100%" :default-sort="{prop: 'formattedTime(applyTime)', order: 'descending'}">
            <el-table-column label="申请人" width="90" fixed="left">
                <template #default="scope">
                    <el-avatar shape="square" :src="userStore.staticImgUrl + scope.row.applyUserImg"
                        size="large" />
                    <span>{{ scope.row.applyNickName }}</span>
                </template>
            </el-table-column>
            <el-table-column label="申请id" width="120" show-overflow-tooltip >
                <template #default="scope">
                    {{ scope.row.applyId }}
                </template>
            </el-table-column>
            <el-table-column label="申请时间" width="100"
            sortable :sort-method="sortDate"
            >
                <template #default="scope">
                    {{ formattedTime(scope.row.applyTime) }}
                </template>
            </el-table-column>
            <el-table-column label="性别" width="60">
                <template #default="scope">
                    {{ scope.row.applySex }}
                </template>
            </el-table-column>
            <el-table-column label="状态" width="80" :filters="[
                { text: '等待同意', value: 'waiting' },
                { text: '已同意', value: 'agree' },
                { text: '已拒绝', value: 'refuse' },
                ]"
                :filter-method="filterTag" :filter-placement="'bottom-end'">
                <template #default="scope">
                    <el-tag v-if="scope.row.status == 'waiting'" type="info" >等待同意</el-tag>
                    <el-tag v-else-if="scope.row.status == 'agree'" type="success" >已同意</el-tag>
                    <el-tag v-else-if="scope.row.status == 'refuse'" type="danger" >已拒绝</el-tag>
                    <div v-else>{{ scope.row.status }}</div>
                </template>
            </el-table-column>
            <el-table-column label="操作" width="160" fixed="right">
                <template #default="scope">
                    <div v-if="scope.row.isMyApply&&scope.row.status=='waiting'">
                        <el-button type="primary" @click="addFriend(scope.row)">同意</el-button>
                        <el-button type="danger" @click="refuseFriend(scope.row)">拒绝</el-button>
                    </div>
                </template>
            </el-table-column>
        </el-table>
    </el-card>
    <el-card v-else-if="currentGroup &&currentGroup == 'newGroup'" class="box-card" style="height: 100%;width: 100%;" shadow="never"
        body-style="padding: 0px;">
        <el-table :data="currentGroupApplyList" style="width: 100%">
            <el-table-column label="申请人" width="90" fixed="left">
                <template #default="scope">
                    <el-avatar shape="square" :src="userStore.staticImgUrl + scope.row.userImg"
                        size="large" />
                    <span>{{ scope.row.userNickName }}</span>
                </template>
            </el-table-column>
            <el-table-column label="申请id" width="100" show-overflow-tooltip >
                <template #default="scope">
                    {{ scope.row.userId }}
                </template>
            </el-table-column>
            <el-table-column label="申请时间" width="100">
                <template #default="scope">
                    {{ formattedTime(scope.row.applyTime) }}
                </template>
            </el-table-column>
            <el-table-column label="申请性别" width="60" >
                <template #default="scope">
                    {{ scope.row.userSex }}
                </template>
            </el-table-column>
            <el-table-column label="群聊名称" width="100">
                <template #default="scope">
                    <el-icon>
                        <ChatDotSquare />
                    </el-icon>
                    <span>
                        {{ scope.row.applyGroupName }}
                    </span>
                </template>
            </el-table-column>
            <el-table-column label="群聊id" width="100" show-overflow-tooltip >
                <template #default="scope">
                    <span>
                        {{ scope.row.applyId }}
                    </span>
                </template>
            </el-table-column>
            <el-table-column label="状态" width="80" :filters="[
                { text: '等待同意', value: 'waiting' },
                { text: '已同意', value: 'agree' },
                { text: '已拒绝', value: 'refuse' },
                ]"
                :filter-method="filterTag" :filter-placement="'bottom-end'">
                <template #default="scope">
                    <el-tag v-if="scope.row.status == 'waiting'" type="info" >等待同意</el-tag>
                    <el-tag v-else-if="scope.row.status == 'agree'" type="success" >已同意</el-tag>
                    <el-tag v-else-if="scope.row.status == 'refuse'" type="danger" >已拒绝</el-tag>
                    <div v-else>{{ scope.row.status }}</div>
                </template>
            </el-table-column>
            <el-table-column label="操作" width="160" fixed="right">
                <template #default="scope">
                    <div v-if="scope.row.ownerId==userStore.get().onlyId&&scope.row.status=='waiting'">
                        <el-button type="primary" @click="handleAgreeApply(scope.row)">同意</el-button>
                        <el-button type="danger" @click="handleRefuseApply(scope.row)">拒绝</el-button>
                    </div>
                </template>
            </el-table-column>
        </el-table>
    </el-card>
    <el-card v-else class="box-card" style="height: 100%;width: 100%;" shadow="never" body-style="padding: 0px;">
        <el-row>
            <el-col :span="4">
                <el-icon>
                    <ChatDotSquare />
                </el-icon>
            </el-col>
            <el-col :span="20">
                <h3>请选择好友或群聊</h3>
            </el-col>
        </el-row>
    </el-card>

</template>
<script lang="ts" setup>

import { confirmGroupApply, confirmUserApply, getGroupApply, getMyFriendsDetail, getSearchGroup, getSearchUser, getUserApply } from '@/api/user/user';
import { useUserDataStore } from '@/stores/userData';
import { ChatDotSquare } from '@element-plus/icons-vue';
import { ElMessage, TableColumnCtx } from 'element-plus';
import { computed, ref, watch, watchEffect } from 'vue';


const userStore = useUserDataStore();
const currentFriendDetail = ref<UserFriendDetailVo>();
const currentGroupDetail = ref<UserGroupVo>();
const currentUserApplyList = ref<UserApplyDetailVo[]>([]);
const currentGroupApplyList = ref<GroupApplyDetailVo[]>([]);
const isLoading = ref(false);
const srcList = ref<string[]>([]);
const props = defineProps<{
    selectFriend?: UserFriend | string;
    selectGroup?: UserGroupVo | string;
}>();

const currentFriend = ref<UserFriend | string>(props.selectFriend);
const currentGroup = ref<UserGroupVo | string>(props.selectGroup);
watchEffect(() => {
    if (props.selectFriend) {
        if (typeof props.selectFriend == 'string') {
            currentFriend.value = props.selectFriend;
        } else {
            currentFriend.value = props.selectFriend;
            console.log('currentFriend.value', currentFriend.value);
            getFriendData(currentFriend.value.onlyId)
            srcList.value = [userStore.staticImgUrl + currentFriend.value?.userImg || ''];
        }
        currentGroup.value = null;
    }else{
        currentFriend.value=null;
        currentGroup.value = props.selectGroup;
        
        console.log(currentGroup.value);
        console.log(currentFriend.value);
    }

});
const getFriendData = async (friendId: string) => {
    getMyFriendsDetail(friendId).then((res) => {
        if (res.code === '200') {
            currentFriendDetail.value = res.data;
            currentFriendDetail.value.birthday=currentFriendDetail.value.birthday;
        }
    });
};

watch(currentFriend, (newVal) => {
    if (newVal&& typeof newVal != 'string') {
        getFriendData(newVal.onlyId);
    }else{
        getFriendApplyData();
    }
    currentFriend.value = newVal;
});
watch(currentGroup, (newVal) => {
    if (newVal&& typeof newVal == 'string') {
        getGroupApplyData();
    }
    currentGroup.value = newVal;
});

const formattedTime = (inputDate: string) => {
    if (inputDate) {
        const bd = inputDate;
        let finalString=''
        let count=0
        // 假设 bd 是类似 {0: 2010, 1: 6, 2: 15, 3: 0, 4: 0}
        for(const i of inputDate){
            if(i=='0'){
                return finalString;
            }
            if(count==2){
                finalString+=i+' '
            }else if(count==5){
                finalString+=i
            }else if(count<3){
                finalString+=i+'-'
            }else{
                finalString+=i+':'
            }
            count++;
        }
        // const year = bd[0];
        // const month = bd[1];
        // const day = bd[2];
        // // 补零处理
        // const mm = Number.parseInt(month) < 10 ? '0' + month : month;
        // const dd = Number.parseInt(day) < 10 ? '0' + day : day;
        // return `${year}-${mm}-${dd}`;
        return finalString;
    }
    return '';
};

const getFriendApplyData = async () => {
    getUserApply(userStore.get().onlyId).then((res) => {
        if (res.code == '200') {
            const tmpList=ref<UserApplyDetailVo[]>([]);
            res.data.forEach(item => {
                let flag=false;
                if(userStore.get().onlyId==item.applyId){
                    const tmp=item.userId;
                    item.userId=item.applyId;
                    item.applyId=tmp;
                    flag=true;
                }
                getSearchUser(userStore.get().id, item.applyId).then(resp => {
                    const{ nickName,userImg,sex } = resp.data.pop();
                    tmpList.value.push({
                        id: item.id,
                        userId: item.userId,
                        applyId: item.applyId,
                        status: item.status,
                        applyTime: item.applyTime,
                        applyNickName: nickName,
                        applySex: sex,
                        applyUserImg: userImg,
                        isMyApply: flag,
                    })
                })
            });
            currentUserApplyList.value = tmpList.value;
        }
    });
};

const getGroupApplyData = async () => {
    getGroupApply(userStore.get().onlyId).then((res) => {
        if (res.code == '200') {
            const tmpList=ref<GroupApplyDetailVo[]>([]);
            res.data.forEach(item=>{
                getSearchGroup(item.applyId).then(groupDetail=>{
                    const{ownerId,groupName,searchUserVos}=groupDetail.data.pop();
                    if(item.userId==userStore.get().onlyId){
                        tmpList.value.push({
                        id: item.id,
                        userId: item.userId,
                        userNickName: userStore.get().nickName,
                        userSex: null,
                        userImg: userStore.get().userImg,
                        applyId: item.applyId,
                        status: item.status,
                        ownerId: ownerId,
                        applyTime: item.applyTime,
                        applyGroupName: groupName,
                        applyGroupUser: searchUserVos,
                    })
                    }else{
                        getSearchUser(userStore.get().id, item.userId).then(userDetail => {
                        const{ nickName,userImg,sex } = userDetail.data.pop();
                        tmpList.value.push({
                        id: item.id,
                        userId: item.userId,
                        userNickName: nickName,
                        userSex: sex,
                        userImg: userImg,
                        applyId: item.applyId,
                        status: item.status,
                        ownerId: ownerId,
                        applyTime: item.applyTime,
                        applyGroupName: groupName,
                        applyGroupUser: searchUserVos,
                    })
                    })
                    }
                })
            })
            currentGroupApplyList.value = tmpList.value;
        }
    });
};
const filterTag = (value: string, row: UserApplyDetailVo) => {
  return row.status === value
}

const sortDate = (a: UserApplyDetailVo, b: UserApplyDetailVo) => {
  return new Date(formattedTime((b.applyTime))).getTime() - new Date(formattedTime(a.applyTime)).getTime()
}

const addFriend=(row: UserApplyDetailVo)=>{
    confirmUserApply({
        id: row.id,
        userId: row.isMyApply?row.applyId:row.userId,
        applyId: row.isMyApply?row.userId:row.applyId,
        status: 'agree',
        applyTime: row.applyTime,
    }).then(res => {
        if (res.code == '200') {
            console.log(res.data);
            ElMessage.success('已同意好友申请');
            getFriendApplyData();
            
        } else {
            ElMessage.error('操作失败，请稍后重试');
        }
    });
    
}
const refuseFriend=(row: UserApplyDetailVo)=>{
    confirmUserApply({
        id: row.id,
        userId: row.isMyApply?row.applyId:row.userId,
        applyId: row.isMyApply?row.userId:row.applyId,
        status: 'refuse',
        applyTime: row.applyTime,
    }).then(res => {
        if (res.code == '200') {
            console.log(res.data);
            ElMessage.success('已拒绝好友申请');
            getFriendApplyData();
        } else {
            ElMessage.error('操作失败，请稍后重试');
        }
    });
}

const handleAgreeApply=(row: GroupApplyDetailVo)=>{
    console.log("同意操作",row);
    confirmGroupApply({
        id: row.id,
        userId: row.userId,
        applyId: row.applyId,
        status: 'agree',
        applyTime: row.applyTime
    }).then(res=>{
        if (res.code == '200') {
            console.log(res.data);
            ElMessage.success('已同意群聊申请');
            getGroupApplyData();
            
        } else {
            ElMessage.error('操作失败，请稍后重试');
        }
    })
}
const handleRefuseApply=(row: GroupApplyDetailVo)=>{
    console.log("拒绝操作",row);
    confirmGroupApply({
        id: row.id,
        userId: row.userId,
        applyId: row.applyId,
        status: 'refuse',
        applyTime: row.applyTime
    }).then(res=>{
        if (res.code == '200') {
            console.log(res.data);
            ElMessage.success('已拒绝群聊申请');
            getGroupApplyData();
        } else {
            ElMessage.error('操作失败，请稍后重试');
        }
    })
}
</script>