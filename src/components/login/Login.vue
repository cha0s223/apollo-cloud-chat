<template>
  <el-form 
  :model="formData"
  style="max-width: 600px"
  ref="loginFormRef"
  status-icon 
  :rules="rules"
  label-width="auto"
  >
    <el-form-item label="账号" prop="account">
        <el-input v-model="formData.account" placeholder="请输入账号"></el-input>
    </el-form-item>
    <el-form-item label="密码" prop="password">
        <el-input v-model="formData.password" placeholder="请输入密码" show-password></el-input>
    </el-form-item>
    <el-form-item>
        <el-col :span="4" v-for="i in btnOffset" :key="i">
        </el-col>
        <el-col :span="4">
        <el-button style="display: flex;float: right;" type="primary" @click="login(loginFormRef)">登录</el-button>
        </el-col>
        
    </el-form-item>
  </el-form>
</template>

<script  lang="ts" setup>
import { ElMessage, FormInstance, FormRules } from 'element-plus';
import {  ref } from 'vue';


const loginFormRef = ref<FormInstance>();
const btnOffset = ref(11);
const emit= defineEmits();

const formData = ref<LoginDao>({
  account: '',
  password: '',
});



const validateAccount = (rule: any, value: string, callback: any) => {
  if (value === '') {
    callback(new Error('请输入账号'));
  } else {
    callback();
  }
};
const validatePassword = (rule: any, value: string, callback: any) => {
  if (value === '') {
    callback(new Error('请输入密码'));
  } else if (value.length < 8) {
    callback(new Error('密码长度不能小于8位'));
  }
  else {
    callback();
  }
};

function checkSpecialChar(rule: any, value: string, callback: any) {
  setTimeout(() => {
    console.log('checkSpecialChar');
        const reg = /^[A-Za-z0-9!@#$%^&`~=_+*\-]+$/;///^[a-zA-Z0-9_]+$/;
        if (!reg.test(value)) {
            callback(new Error('密码不能包含特殊字符'));
        } else {
        callback();
        }
    }, 1000);
}

const rules = ref<FormRules<typeof formData>>({
    account: [
    { validator: validateAccount, trigger: 'blur' },
    ],
    password: [
    { validator: validatePassword, trigger: 'blur' },
    { validator: checkSpecialChar, trigger: 'blur' },
    ]
})

const login = (formEl: FormInstance|undefined) => {
    if (!formEl) return
  formEl.validate((valid) => {
    if (valid) {
      console.log('submit!')
      emit('loginEvent',formData.value);
      // getLogin(formData.value).then((res) => {
      //   console.log(res.data);
      //   ElMessage({
      //       type: 'success',
      //       message: '登陆成功！'
      //   });
      // });
    } else {
      console.log('error submit!')
    }
  });
};

</script>

<style scoped>
*{
    color: rgb(255, 255, 255);
}
</style>