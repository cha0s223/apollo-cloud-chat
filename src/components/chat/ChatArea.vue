<template>
  <el-card  v-if="friendId" style="height: 100%;width: 100%;" shadow="never" body-style="padding: 0px;">
    <chat-with-friend 
    :friend-id="friendId" 
    :friend-nick-name="friendName" 
    :friend-avatar="friendAvatar" 
    :currentMessage="currentChatMessages"
    @send-message="sendPrivateMessage" 
    @upload="handleUploadFile"
    @loadHistory="handleLoadHistory"
    />
  </el-card>

  <el-card v-else-if="groupId" style="height: 100%;width: 100%;" shadow="never" body-style="padding: 0px;">
    <chat-with-group 
    :group-id="groupId" 
    :group-name="groupName" 
    :group-user="groupUser" 
    :currentMessage="currentChatMessages"
    @send-message="sendGroupMessage" 
    @upload="handleUploadFile"
    @loadHistory="handleLoadHistory"
    />
  </el-card>
  <el-card v-else style="height: 100%;width: 100%;" shadow="never" body-style="padding: 0px;">
    <h1>新的聊天从这里开始</h1>
    <h4>快和朋友一起聊天吧</h4>
  </el-card>
</template>
<script lang="ts" setup>
import { useCurrentMessageStore } from '@/stores/currentMessage';
import { useUserDataStore } from '@/stores/userData';
import {  computed, ref, watch, watchEffect } from 'vue';
import ChatWithGroup from './ChatWithGroup.vue';
import ChatWithFriend from './ChatWithFriend.vue';
import { getGroupUsersBaseInfo } from '@/api/user/user';
const props = defineProps<{
  friendId: string;
  friendNickName: string;
  friendAvatar: string;
  groupId: string;
  groupName: string;
}>();

const friendId = ref(props.friendId);
const friendName = ref(props.friendNickName);
const friendAvatar = ref(props.friendAvatar);
const originMessage = ref<ChatMessage[]>([]);
const groupId = ref(props.groupId);
const groupName = ref(props.groupName);
const groupUser = ref<UserBaseInfo[]>([]);
// const currentMessage = ref<ChatMessage[]>([]);
const ws= ref(useCurrentMessageStore().ws);
const messageStore = useCurrentMessageStore();
const userStore = useUserDataStore();
const currentUserId = computed(() => userStore.get().onlyId);

watch(() => messageStore.get(), (newMessages) => {
  originMessage.value = newMessages || [];
}, { deep: true ,immediate: true });

// 计算当前聊天对象的消息列表
const currentChatMessages = computed(() => {
  if (friendId.value) {
    // 好友聊天过滤
    return originMessage.value.filter(msg =>
      (msg.fromId === currentUserId.value && msg.toId === friendId.value) ||
      (msg.fromId === friendId.value && msg.toId === currentUserId.value)
    );
  } else if (groupId.value) {
    // 群组聊天过滤
    return originMessage.value.filter(msg => msg.toId === groupId.value && msg.isGroup === "1");
  }
  return [];
});
watchEffect(() => {
  friendId.value = props.friendId;
  friendName.value = props.friendNickName;
  friendAvatar.value = props.friendAvatar;
  groupId.value = props.groupId;
  groupName.value = props.groupName;
  ws.value=useCurrentMessageStore().ws
  // if(friendId.value){
  //   currentMessage.value = originMessage.value?.filter((message) => {
  //   return (message.fromId === friendId.value && message.toId === currentUserId.value) ||
  //     (message.fromId === currentUserId.value && message.toId === friendId.value);
  // });
  // }else {
  //   currentMessage.value = originMessage.value?.filter((message) => {
  //   return message.toId === groupId.value;
  //   });
  // }
});
watch(groupId, (newGroupId) => {
  if (newGroupId) {
    getGroupUsersBaseInfo(newGroupId).then((res) => {
      groupUser.value = res.data;
    });
  }
  groupId.value = newGroupId;
});
// 处理子组件加载的历史消息
const handleLoadHistory = (historyMessages: ChatMessage[]) => {
  // 将历史消息合并到 originMessage 前面，并确保不重复
  const existingIds = new Set(originMessage.value.map(msg => msg.id));
  const uniqueHistory = historyMessages.filter(msg => !existingIds.has(msg.id));

  // 更新本地和 Store
  originMessage.value = [...uniqueHistory, ...originMessage.value];
  messageStore.set(originMessage.value); // 更新 Store
};

// 修改发送私聊消息的方法
const sendPrivateMessage = (msText: string, file?: FileVo) => {
  if ((msText !== '' || file != null) && ws.value && ws.value.readyState === WebSocket.OPEN) {
    // 使用纯时间戳作为临时ID
    const tempId = Date.now().toString();
    
    const chatMessage: ChatMessage = {
      id: tempId,
      type: "send", // 标记为临时发送消息
      fromId: currentUserId.value,
      toId: friendId.value,
      sendText: msText === '' ? null : msText,
      isGroup: "0",
      fileName: file?.fileName,
      fileUrl: file?.fileUrl,
      fileSize: file?.fileSize,
      sendTime: new Date().toISOString().slice(0, 19)
    };
    
    // 添加到本地和store
    originMessage.value.push(chatMessage);
    messageStore.set([...originMessage.value]); // 使用新数组更新store，确保响应式
    
    // 发送到服务器
    const serverMessage = { ...chatMessage };
    // 不删除id，让服务器知道这条消息的临时ID，用于回执
    ws.value.send(JSON.stringify(serverMessage));
  }
};

// 修改发送群组消息的方法
const sendGroupMessage = (msText: string, file?: FileVo) => {
  if ((msText !== '' || file != null) && ws.value && ws.value.readyState === WebSocket.OPEN) {
    // 使用纯时间戳作为临时ID
    const tempId = Date.now().toString();
    
    const chatMessage: ChatMessage = {
      id: tempId,
      type: "send", // 标记为临时发送消息
      fromId: currentUserId.value,
      toId: groupId.value,
      sendText: msText === '' ? null : msText,
      isGroup: "1",
      fileName: file?.fileName,
      fileUrl: file?.fileUrl,
      fileSize: file?.fileSize,
      sendTime: new Date().toISOString().slice(0, 19)
    };
    
    // 添加到本地和store
    originMessage.value.push(chatMessage);
    messageStore.set([...originMessage.value]); // 使用新数组更新store，确保响应式
    
    // 发送到服务器
    const serverMessage = { ...chatMessage };
    // 不删除id，让服务器知道这条消息的临时ID，用于回执
    ws.value.send(JSON.stringify(serverMessage));
  }
};

const handleUploadFile=(res:ApiResponse<FileVo>)=>{
  console.log(res);
  if (res.code=="200" && ws.value && ws.value.readyState === WebSocket.OPEN) {
    {
      if(friendId.value){
        sendPrivateMessage('',res.data);
      }else{
        sendGroupMessage('',res.data);
      }
    }
  }
}

</script>