<template>
<el-card body-style="padding: 0px;" style="max-width: 90%;height: 100%;" shadow="never">
<h1>我的信息</h1>
<div v-if="!isLoading">
<el-form
 ref="ruleFormRef"
 :inline="true"
 :model="userInfo" 
 label-width="90px"
 :rules="rules"
 status-icon 

 >
    <el-form-item label="用户唯一id">
        <el-input v-model="userInfo.onlyId" :disabled="isModify"></el-input>
    </el-form-item>
    <el-form-item label="昵称">
        <el-input v-model="userInfo.nickName" :disabled="isModify"></el-input>
    </el-form-item>
    <el-form-item label="生日">
        <el-date-picker
            v-model="userInfo.birthday"
            type="date"
            placeholder="Pick a day"
            style="width: 200px;"
            :disabled-date="disabledDate"
            :disabled="isModify"
        />
    </el-form-item>
    <el-form-item label="性别">
        <el-select v-model="userInfo.sex" placeholder="请选择性别" :disabled="isModify" style="width: 200px;">
          <el-option 
          v-for="item in sexOptions" 
            :key="item.value"
            :label="item.label"
            :value="item.value"
            :disabled="isModify"
          />
        </el-select>
    </el-form-item>
    <el-form-item label="账户">
        <el-input v-model="userInfo.account" disabled></el-input>
    </el-form-item>
    <el-form-item label="密码">
        <el-input v-model="userInfo.password" disabled></el-input>
    </el-form-item>
    <el-form-item label="手机号">
        <el-input v-model="userInfo.phone" :disabled="isModify"></el-input>
    </el-form-item>
    <el-form-item label="邮箱">
        <el-input v-model="userInfo.email" :disabled="isModify"></el-input>
    </el-form-item>
    <el-form-item label="头像">
        <el-upload  
    class="avatar-uploader"
    action="/api/apollo-cloud-user/user/uploadImg"
    :headers="{token: token}"
    :show-file-list="false"
    :data="{id: store.get().id}"
    :before-upload="beforeAvatarUpload"
    :on-success="handleAvatarSuccess"
    :disabled="isModify"
  >
    <img v-if="userInfo.userImg" :src="store.staticImgUrl+userInfo.userImg" class="avatar" />
    <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
  </el-upload>
    </el-form-item>
    <el-form-item>
        <el-row>
          <el-col :span="2">
            <el-button type="primary" @click="handleModify">{{ isModify? "修改":"取消" }}</el-button>
          </el-col>
          <el-col :offset="7" :span="10" v-if="!isModify">
            <el-row>
              <el-col :span="2">
                <el-button type="warning" @click="submitForm(ruleFormRef)">确认</el-button>
              </el-col>
              <el-col :offset="20" :span="2">
                <el-button @click="resetForm(ruleFormRef)">重置</el-button>
              </el-col>
            </el-row>
          </el-col>
        <div v-else>
        
        </div>
        </el-row>
        
        
        
    </el-form-item>
</el-form>
</div>
<div v-else>
    <el-skeleton :rows="5" animated />
    <el-skeleton style="--el-skeleton-circle-size: 100px" animated >
    <template #template>
      <el-skeleton-item variant="circle" />
    </template>
  </el-skeleton>
</div>

</el-card>
</template>
<script lang="ts" setup>
import { getUserAllInfo, updateUserAllInfo} from '@/api/user/user';
import { useTokenStore } from '@/stores/token';
import { useUserDataStore } from '@/stores/userData';
import { Plus } from '@element-plus/icons-vue';
import { ElMessage, FormInstance, FormRules, UploadProps } from 'element-plus';
import { ref, watchEffect } from 'vue';

const store= useUserDataStore();
const token= useTokenStore().get();
const userInfo = ref<UserForm>({
    onlyId: '',
    nickName: '',
    birthday: new Date(),
    sex: '',
    account: '',
    password: '',
    phone: '',
    email: '',
    userImg: ''
});
const originUserData=ref<UserAllInfo>();
const ruleFormRef = ref<FormInstance>();
const isModify= ref<Boolean>(true);
const isLoading= ref<Boolean>(true);

interface UserForm {
    onlyId: string;
    nickName: string;
    birthday: Date;
    sex: string;
    account: string;
    password: string;
    phone: string;
    email: string;
    userImg: string
}


const disabledDate = (time: Date) => {
  return time.getTime() > Date.now()
}

const handleAvatarSuccess: UploadProps['onSuccess'] = (
  response,
  uploadFile
) => {
  userInfo.value.userImg = URL.createObjectURL(uploadFile.raw!)
  getUserData();
  useUserDataStore().set({
    userImg: userInfo.value.userImg,
    id: store.get().id,
    nickName: userInfo.value.nickName,
    onlyId: userInfo.value.onlyId
  });
  ElMessage.success('上传成功');
}

const beforeAvatarUpload: UploadProps['beforeUpload'] = (rawFile) => {
  if (rawFile.type !== 'image/jpeg') {
    ElMessage.error('Avatar picture must be JPG format!')
    return false
  } else if (rawFile.size / 1024 / 1024 > 5) {
    ElMessage.error('Avatar picture size can not exceed 5MB!')
    return false
  }
  return true
}

const rules =ref<FormRules<UserForm>> ({
    onlyId: [
        { required: true, message: '请输入用户唯一id', trigger: 'blur' },
        { min: 8, max: 100, message: '长度在 2 到 100 个字符', trigger: 'blur' }
    ],
    nickName: [
        { required: true, message: '请输入昵称', trigger: 'blur' },
        { min: 2, max: 50, message: '长度在 2 到 50 个字符', trigger: 'blur' }
    ],
    birthday: [
        { required: true, message: '请选择生日', trigger: 'change' }
    ],
    sex: [
        { required: true, message: '请选择性别', trigger: 'change' }
    ],
    phone: [
        { pattern: /^1[34578]\d{9}$/, message: '手机号格式错误', trigger: 'blur' }
    ],
    email: [
        { type: 'email', message: '邮箱格式错误', trigger: 'blur' }
    ]
}
)
const sexOptions = [
{
    value: '男',
    label: '男',
  },
  {
    value: '女',
    label: '女',
  },
]
const resetForm = (formEl: FormInstance | undefined) => {
  if (!formEl) return;
  getUserData();
  formEl.resetFields();
}
const submitForm = async (formEl: FormInstance | undefined) => {
  if (!formEl) return
  await formEl.validate((valid, fields) => {
    if (valid) {
      console.log('submit!')
      updateUserAllInfo({
          id: store.get().id,
          onlyId: userInfo.value.onlyId,
          nickName: userInfo.value.nickName,
          birthday: userInfo.value.birthday,
          sex: userInfo.value.sex,
          account: userInfo.value.account,
          password: userInfo.value.password,
          phone: userInfo.value.phone,
          email: userInfo.value.email,
          userImg: userInfo.value.userImg,
      }).then((res)=>{
        console.log(res);
        if(res.code !== "200"){
          ElMessage.error('修改失败');
          return;
        }
        ElMessage.success('修改成功');
        getUserData();
      })
    } else {
      console.log('error submit!', fields)
    }
  })
}
const handleModify = () => {
    isModify.value = !isModify.value;
}

getUserData();
function getUserData(){
    getUserAllInfo(store.get().id).then((res)=>{
        const { account,password,phone,email,userImg,onlyId,nickName,birthday,sex } = res.data;
        userInfo.value = 
        { 
            onlyId:onlyId,
            nickName: nickName,
            birthday: birthday,
            sex: sex,
            account: account,
            password: password,
            phone: phone,
            email: email,
            userImg: userImg
        };
        store.set({
            userImg: userImg,
            id: store.get().id,
            nickName: nickName,
            onlyId: onlyId
        });
        originUserData.value = res.data;
    })
    isLoading.value = false;
}

// const handleChanges = (file: File) => {
//   uploadUserAvatar(
//     {
//       id: store.get().id,
//       file: file
//     }
//   ).then((res)=>{
//     userInfo.value.userImg = res.data;
//     useUserDataStore().set({
//       userImg: res.data,
//       id: store.get().id,
//       nickName: store.get().nickName,
//       onlyId: store.get().onlyId
//     });
//     ElMessage.success('上传成功');
//   })
// }
</script>

<style scoped>
.avatar-uploader .avatar {
  width: 178px;
  height: 178px;
  display: block;
}
</style>

<style>
.avatar-uploader .el-upload {
  border: 1px dashed var(--el-border-color);
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
}

.avatar-uploader .el-upload:hover {
  border-color: var(--el-color-primary);
}

.el-icon.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 150px;
  height: 150px;
  text-align: center;
}
</style>