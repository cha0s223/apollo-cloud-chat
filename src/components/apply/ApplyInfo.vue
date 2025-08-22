<template>
<el-card shadow="hover" style="background-color:rgba(0,0,0,0);">
        <el-tabs v-model="activeTab" stretch="false">
          <el-tab-pane label="新朋友" name="newFriends">
            <UserFriendApply/>
          </el-tab-pane>
          <el-tab-pane label="群通知" name="newGroups">
            <UserGroupApply/>
          </el-tab-pane>
        </el-tabs>
      </el-card>
</template>
<script lang="ts" setup>
import { ref } from 'vue';
import UserFriendApply from './UserFriendApply.vue';
import UserGroupApply from './UserGroupApply.vue';

const activeTab = ref('newFriends');


</script>