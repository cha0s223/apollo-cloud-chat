<template>
<el-card shadow="never" body-style="padding: 0px;" >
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
</template>
<script lang="ts" setup>
import { confirmUserApply, getMyFriendsDetail, getSearchUser, getUserApply } from '@/api/user/user';
import { useUserDataStore } from '@/stores/userData';
import { ElMessage } from 'element-plus';
import { ref } from 'vue';


const currentUserApplyList = ref<UserApplyDetailVo[]>([]);
const currentFriendDetail = ref<UserFriendDetailVo>();
const userStore = useUserDataStore();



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
                getMyFriendsDetail(item.applyId).then(resp => {
                    const{ nickName,userImg,sex } = resp.data;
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

getFriendApplyData();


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
        } else {
            ElMessage.error('操作失败，请稍后重试');
        }
    });
}
</script>