<template>
    <p>创建群聊</p>
    <el-scrollbar height="400px" >
    <ElCard body-style="padding:0px;" shadow="never" >
        <el-form :model="formData" :rules="formRule" ref="ruleFormRef">
    <el-transfer 
    v-model="rightValue" 
    :right-default-checked="[0]" 
    :data="data" 
    :titles="['好友', '群聊成员']" 
    :format="{
        noChecked: '${total}',
        hasChecked: '${checked}/${total}',
    }" style="text-align: left; display: inline-block;" 
    @change="handleChange" filterable>
        <template #default="{ option }">
                 <el-avatar shape="square" :src="userStore.staticImgUrl + option.data.userImg"
                        size="small" />
                    <el-text truncated class="overNone">{{ option.label }}</el-text>
        </template>
        <template #right-footer>
                <el-form-item label="群聊id" prop="groupId">
                <el-input v-model="formData.groupId"  placeholder="请输入群id"  clearable/>
                </el-form-item>
                <el-form-item label="群聊名称" prop="groupName">
                    <el-input v-model="formData.groupName"  placeholder="请输入群名称" clearable/>
                </el-form-item>
                <el-form-item label="群聊介绍">
                    <el-input type="textarea" v-model="formData.groupIntroduction" :rows="2" placeholder="请输入群介绍" clearable/>
                </el-form-item>
                <el-button class="transfer-footer" type="primary" size="small" style="float: right;"
                @click="submitForm(ruleFormRef)">创建</el-button>
     
        </template>
    </el-transfer>
</el-form>
</ElCard>
</el-scrollbar>
</template>
<script lang="ts" setup>
import { createUserGroup } from '@/api/user/user';
import { useUserDataStore } from '@/stores/userData';

import { ElAvatar, ElMessage, ElText, FormInstance, FormRules, TransferDirection, TransferKey } from 'element-plus';
import { ref, watchEffect } from 'vue';

interface Option {
    key: number;
    label: string;
    data: UserFriend;
    disabled?: boolean;
}
interface RuleForm{
    groupId:string,
    groupName: string
    groupIntroduction?: string,
}
const ruleFormRef = ref<FormInstance>()
const formData=ref<RuleForm>({
    groupId: '',
    groupName: '',
    groupIntroduction: ''
});

const formRule=ref<FormRules<RuleForm>>({
    groupId: [
    {
      required: true,
      message: '请输入群Id!',
      trigger: 'blur',
    },
  ],
  groupName: [
    {
      required: true,
      message: '请输入群名称!',
      trigger: 'blur',
    },
  ],
})
const props = defineProps<{
    myFriendList: UserFriend[]
}>();
const emit=defineEmits(['handleCloseDialog']);
const friendList = ref(props.myFriendList);
watchEffect(() => {
    friendList.value = props.myFriendList;
});

const userStore = useUserDataStore();
const rightValue = ref([0]);

const generateData = (): Option[] => {
    const data: Option[] = [];
    data.push({
        key: 0,
        data: {
            onlyId: userStore.get().onlyId,
            nickName: userStore.get().nickName,
            userImg: userStore.get().userImg
        },
        label: `${userStore.get().nickName}(${userStore.get().onlyId})`,
        disabled: true
    })
    for (let i = 0; i < friendList.value.length; i++) {
        const item = friendList.value[i];
        data.push({
            key: i+1,
            data: item,
            label: `${item.nickName}(${item.onlyId})`,
            disabled: false
        });
    }
    return data;
};
const data = ref(generateData());
const submitForm = async (formEl: FormInstance | undefined) => {
  if (!formEl) return
  await formEl.validate((valid, fields) => {
    if (valid) {
      if(rightValue.value.length<2){
        ElMessage.error("请拉好友创建群聊！")
      }else{
        const tmpGroupList =ref<UserFriend[]>([])
        rightValue.value.forEach(i=>tmpGroupList.value.push(data.value[i].data))
        createUserGroup({
          ownerId:userStore.get().onlyId,
          groupId: formData.value.groupId,
          groupName: formData.value.groupName,
          groupImg: "",
          groupIntroduction: formData.value.groupIntroduction,
          groupUser: tmpGroupList.value
        }).then(res => {
          if (res.code === "200") {
            ElMessage.success("创建成功")
            emit('handleCloseDialog');
          }
        })
      }
    } else {
      console.log('error submit!', fields)
    }
  })
}

const handleChange = (
    value: TransferKey[],
    direction: TransferDirection,
    movedKeys: TransferKey[]
) => {
    console.log(value, direction, movedKeys)
}
</script>
<style scoped>
.overNone{
    width: 80%; 
    float: right;
    overflow: hidden !important; 
    white-space: nowrap !important; 
    text-overflow: ellipsis !important; 
    display: block !important;
    
 }
</style>