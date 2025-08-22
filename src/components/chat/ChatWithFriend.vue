<template>
<el-row>
      <el-col :span="24">
        <br />
        <span>{{ friendName }}</span>
      </el-col>
    </el-row>
    <el-row>
      <el-col :span="24">
        <el-scrollbar height="290px" ref="scrollbarRef" always>
          <div  ref="innerRef">
            <a  href="#" v-if="hasMoreMessages" :loading="loading" @click="loadMoreMessages">加载更多消息</a>
          <p  v-for="(item, index) in currentMessage" :key="index"  >
            <el-row v-if="item.fromId==userStore.get().onlyId">
              <el-col :span="22">
                <el-card shadow="never" body-style="padding: 5px;float:right;"style="background-color: #1e6eff;color: white;border: 0px;max-width: 90%;width: fit-content;word-break: break-word;float: right;">
                  <el-text class="mx-1" v-if="item.sendText!=null" style="color: white;">{{ item.sendText }}</el-text>
                  <div v-else>
                      <el-row>
                        <el-col :span="24">
                          <el-link :href="fileUrl+item.fileUrl" type="success" target="_blank">{{ item.fileName }}</el-link>
                        </el-col>
                      </el-row>
                      <el-row justify="end">
                        <el-col :span="25">
                          <el-text class="mx-1" size="small" style="color: white;">文件大小：{{ item.fileSize/(1024*1024)>0.01?`${(item.fileSize/(1024*1024)).toFixed(2)}MB`:`${(item.fileSize/1024).toFixed(2)}KB` }}</el-text>
                        </el-col>
                      </el-row>
                    </div>
                </el-card>
              </el-col>
              <el-col :span="2">
                <el-image
                  style="width: 40px; height: 40px"
                  :src="userStore.staticImgUrl + userStore.get().userImg "   
                  show-progress
                  fit="cover"
                  />
                  <!-- userStore.staticImgUrl +groupUser.find(user=> user.onlyId==item.fromId).userImg -->
              </el-col>
            </el-row>
            <el-row v-else-if="item.fromId==friendId" justify="end">
              <el-col :span="2">
                <el-image
                  style="width: 40px; height: 40px"
                  :src="userStore.staticImgUrl +friendAvatar"   
                  show-progress
                  fit="cover"
                  />
                  <!--  -->
              </el-col>
              <el-col :span="22">
                <el-card  body-style="padding: 5px;"  style="border: 0px;max-width: 90%;width: fit-content;word-break: break-word;">
                    <el-text class="mx-1" v-if="item.sendText" >{{ item.sendText }}</el-text>
                    <div v-else>
                      <el-row>
                        <el-col :span="24">
                          <el-link :href="fileUrl+item.fileUrl" target="_blank">{{ item.fileName }}</el-link>
                        </el-col>
                      </el-row>
                      <el-row justify="end">
                        <el-col :span="25">
                          <el-text class="mx-1" size="small" >文件大小：{{ item.fileSize/(1024*1024)>0.01?`${(item.fileSize/(1024*1024)).toFixed(2)}MB`:`${(item.fileSize/1024).toFixed(2)}KB` }}</el-text>
                        </el-col>
                      </el-row>
                    </div>
                </el-card>
              </el-col>
            </el-row>
            <el-row v-else justify="center">
              <el-col :span="24">
                {{ item.sendText }}
              </el-col>
            </el-row>
          </p>
        </div>
        </el-scrollbar>
      </el-col>
    </el-row>
    <!-- <el-row>
      <el-col :span="24">
        <span>Footer content</span>
      </el-col>
    </el-row>
    <el-row>
      <el-col :span="24">
        <el-scrollbar height="105px">
          <el-input v-model="text" type="textarea" :rows="6"></el-input>
        </el-scrollbar>
      </el-col>
    </el-row>
    <el-row>
      <el-col :offset="19" :span="4">
        <el-button type="primary" @click="sendPrivateMessage">发送消息</el-button>
      </el-col>
    </el-row> -->
    <!-- <input-area :msText="text" @send-message="sendPrivateMessage"/> -->
     <input-area @send-msg="sendPrivateMessage" @upload-file="handleUploadFile"/>
</template>
<script lang="ts" setup>
import { useUserDataStore } from '@/stores/userData';
import { nextTick, onMounted, ref, watch, watchEffect } from 'vue';
import InputArea from '../emoji/InputArea.vue';
import { useCurrentMessageStore } from '@/stores/currentMessage';
import { getPrivateChatHistory } from '@/api/chat/chat';
import { useChatHistoryStore } from '@/stores/useChatHistory';

const userStore = useUserDataStore();
const chatHistoryStore = useChatHistoryStore();
const messageStore = useCurrentMessageStore();
const fileUrl = useCurrentMessageStore().staticFileUrl;
const pageSize = ref(11);
const hasMoreMessages = ref(false);
const loading = ref(false);
const props=defineProps<{
  friendId: string;
  friendNickName: string;
  friendAvatar: string;
  currentMessage: ChatMessage[];
}>();

const emit=defineEmits(['send-message','upload']);
const friendId = ref(props.friendId);
const friendName = ref(props.friendNickName);
const friendAvatar = ref(props.friendAvatar);
const currentMessage = ref<ChatMessage[]>([]);
// 用于跟踪已加载消息的ID，防止重复

// watchEffect(() => {
//   friendId.value = props.friendId;
//   friendName.value = props.friendNickName;
//   friendAvatar.value = props.friendAvatar;
//   currentMessage.value = props.currentMessage?props.currentMessage:[];
//   console.log(currentMessage.value);
//   // 当收到新消息时，更新已加载消息ID集合
//   if (props.currentMessage) {
//     // 获取当前消息中的所有ID
//     const currentIds = new Set(props.currentMessage.map(msg => msg.id).filter(id => id));
    
//     // 更新本地消息
//     currentMessage.value = props.currentMessage;
    
//     // 更新已加载消息ID集合
//     props.currentMessage.forEach(msg => {
//       if (msg.id) loadedMessageIds.value.add(msg.id);
//     });
//   }
// });
watch(() => props.friendId, (newVal, oldVal) => {
  console.log(`friendId changed from ${oldVal} to ${newVal}`);
  if (newVal !== oldVal) {
    friendId.value = newVal;
    // resetChatState();
    nextTick(() => {
      checkHistoryMessages();
    });
  }
}, { immediate: true });
watch(() => props.friendNickName, (newVal) => {
  friendName.value = newVal;
});

watch(() => props.friendAvatar, (newVal) => {
  friendAvatar.value = newVal;
});

// 加载更多历史消息
const loadMoreMessages = async () => {
  if (loading.value) return;
  
  loading.value = true;
  const currentPage = chatHistoryStore.getCurrentPage(friendId.value);
  console.log(`开始加载好友 ${friendId.value} 的历史消息，页码: ${currentPage}`);
  
  try {
    const res = await getPrivateChatHistory({
      friendId: friendId.value, 
      page: currentPage, 
      size: pageSize.value
    });
    
    if (res.code === "200" && res.data && res.data.length > 0) {
      console.log(`获取到 ${res.data.length} 条历史消息`);
      
      // 过滤掉已加载的消息，避免重复
      const newMessages = res.data.filter(msg => 
        !chatHistoryStore.isMessageLoaded(friendId.value, msg)
      );
      
      console.log(`过滤后剩余 ${newMessages.length} 条新消息`);
      
      if (newMessages.length > 0) {
        // 标记消息为已加载
        newMessages.forEach(msg => {
          chatHistoryStore.markMessageLoaded(friendId.value, msg);
        });
        
        // 按时间排序
        const sortedMessages = [...newMessages].sort((a, b) => {
          const timeA = new Date(a.sendTime).getTime();
          const timeB = new Date(b.sendTime).getTime();
          return timeA - timeB;
        });
        
        // 添加到全局消息存储
        sortedMessages.forEach(msg => {
          // 通过messageStore将消息添加到全局存储
          messageStore.add(msg);
        });
        
        // 更新当前页码
        chatHistoryStore.setCurrentPage(friendId.value, currentPage + 1);
        
        // 通过父组件重新获取最新消息列表
        // 这些消息现在应该包含新加载的历史消息
        currentMessage.value = messageStore.get() || [];
      }
      
      // 判断是否还有更多历史消息
      hasMoreMessages.value = res.data.length >= pageSize.value;
    } else {
      hasMoreMessages.value = false;
    }
  } catch (error) {
    console.error('加载历史消息失败', error);
  } finally {
    loading.value = false;
  }
};

const innerRef = ref<HTMLDivElement>()
const scrollbarRef = ref()

watch(() => props.currentMessage, (newMessages) => {
  if (newMessages && Array.isArray(newMessages)) {
    // 更新当前显示的消息
    currentMessage.value = [...newMessages];
    
    // 同步到历史记录Store
    if (friendId.value) {
      newMessages.forEach(msg => {
        chatHistoryStore.markMessageLoaded(friendId.value, msg);
      });
    }
    
    console.log(`更新好友 ${friendId.value} 的消息列表，共 ${newMessages.length} 条消息`);
  }
}, { immediate: true, deep: true });


// 检查是否有历史消息
const checkHistoryMessages = async () => {
  try {
    console.log(`检查好友 ${friendId.value} 的历史消息`);
    const res = await getPrivateChatHistory({
      friendId: friendId.value, 
      page: 1, 
      size: 1
    });
    
    // 如果有结果，并且有数据，则表示有历史消息
    if (res.code === "200" && res.data && res.data.length > 0) {
      // 检查返回的消息是否已经在当前消息列表中
      const isNewMessage = res.data.some(msg => 
        !chatHistoryStore.isMessageLoaded(friendId.value, msg)
      );
      
      hasMoreMessages.value = isNewMessage;
    } else {
      hasMoreMessages.value = false;
    }
    
    console.log(`历史消息检查结果: ${hasMoreMessages.value ? '有更多历史消息' : '没有更多历史消息'}`);
  } catch (error) {
    console.error('检查历史消息失败', error);
    hasMoreMessages.value = false;
  }
};



// 当好友ID变化时，重置状态并检查历史消息
watch(friendId, async (newVal) => {
  if (friendId.value!==newVal) {
    resetChatState();
    // 异步检查新群组是否有历史消息
    nextTick(() => {
      checkHistoryMessages();
    });
  }
}, { immediate: true });


// 组件挂载时检查历史消息
onMounted(() => {
  if (friendId.value) {
    // 从Store恢复页码状态
    console.log(`组件挂载，好友ID: ${friendId.value}，当前页码: ${chatHistoryStore.getCurrentPage(friendId.value)}`);
    checkHistoryMessages();
  }
});

// 完全重置状态的函数
const resetChatState = () => {
  console.log(`重置好友 ${friendId.value} 的聊天状态`);
  // 只重置页码，不清除已加载消息ID
  chatHistoryStore.resetChatHistory(friendId.value);
  hasMoreMessages.value = false;
};

const sendPrivateMessage=(msText:string)=>{
  emit('send-message',msText,null);
}

const handleUploadFile=(res:ApiResponse<FileVo>)=>{
  emit('upload',res);
}
</script>