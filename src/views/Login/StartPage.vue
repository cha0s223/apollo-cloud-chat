<template>
  <div class="background">
  <NoAuthLayout>
    <template #aside>
      <div class="logo">
      </div>
    </template>
    <template #header>
    </template>
    <template #default>
      <h1>新的聊天从这里开始</h1>
      <el-card shadow="hover" style="background-color:rgba(0,0,0,0);">
        <el-tabs v-model="activeTab" stretch="false">
          <el-tab-pane label="登录" name="login">
            <Login  @loginEvent="handleLoginEvent"/>
          </el-tab-pane>
          <el-tab-pane label="注册" name="register">
            <Register />
          </el-tab-pane>
        </el-tabs>
      </el-card>
    </template>
    <template #footer>
      <div class="footer">
        <span>© 2025 Company Name</span>
      </div>
    </template>
  </NoAuthLayout>
</div>
</template>

<script setup lang="ts">
import NoAuthLayout from '@/layout/NoAuthLayout/NoAuthLayout.vue';
import { ref } from 'vue';
import Login from '@/components/login/Login.vue';
import  Register  from '@/components/register/Register.vue';
import { login as getLogin } from '@/api/auth/auth';
import { ElMessage } from 'element-plus';
import { useTokenStore } from '@/stores/token';
import { getUserBaseInfo } from '@/api/user/user';
import { useUserDataStore } from '@/stores/userData';
import router from '@/router';

const activeTab = ref('login');


function handleLoginEvent(data: LoginDao) {
      getLogin(data).then((res) => {
        useTokenStore().set(res.data);
        getUserBaseInfo().then((data) => {
            const result=data.data;
            useUserDataStore().set(result);
            router.push({ path: '/main/chat' });
            ElMessage({
            type: 'success',
            message: `欢迎${result.nickName}！`
            });
        });
      });
}

</script>

<style scoped>
/* .background{
  background-image: url('@/assets/background.jpg');
  
} */

/* *{
  color: #fff;
} */
/* 背景色设置为透明 */
/* :deep(.el-input__wrapper){
  background-color:rgba(0,0,0,0);
} */

/* //输入框颜色 */
/* :deep(.el-input__inner) {
  background-color: rgba(0, 0, 0, 0) !important;
    color: #fff;
} */

/* //历史记录后自动补充的颜色 */
/* :deep(input:-webkit-autofill) {
  -webkit-text-fill-color: #fff;
  transition: background-color 5000s ease-out 0.5s;
} */

/* //提示框的字体颜色 */
/* :deep(input::-webkit-input-placeholder) {
  color: #fff;
} */
</style>