<template>
<el-card class="box-card" style="height: 100%;width: 100%;" shadow="never"
        body-style="padding: 0px;">
        <el-table :data="currentGroupApplyList" :default-sort="{prop: 'formattedTime(applyTime)', order: 'descending'}" style="width: 100%"  >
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
            <el-table-column label="申请时间" width="100" sortable :sort-method="sortDate">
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
</template>
<script lang="ts" setup>
import { confirmGroupApply, getGroupApply, getMyFriendsDetail, getSearchGroup } from '@/api/user/user';
import { useUserDataStore } from '@/stores/userData';
import { ElMessage } from 'element-plus';
import { ref } from 'vue';


const currentGroupApplyList = ref<GroupApplyDetailVo[]>([]);
const userStore = useUserDataStore();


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
                        getMyFriendsDetail(item.userId).then(userDetail => {
                        const{ nickName,userImg,sex } = userDetail.data;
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

getGroupApplyData();
const sortDate = (a: UserApplyDetailVo, b: UserApplyDetailVo) => {
  return new Date(formattedTime((b.applyTime))).getTime() - new Date(formattedTime(a.applyTime)).getTime()
}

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

const filterTag = (value: string, row: UserApplyDetailVo) => {
  return row.status === value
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
        } else {
            ElMessage.error('操作失败，请稍后重试');
        }
    })
}
</script>