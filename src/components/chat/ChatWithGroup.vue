<template>
<el-row>
      <el-col :span="24">
        <br />
        <span>{{ groupName }}</span>
      </el-col>
    </el-row>
    <el-row>
      <el-col :span="24">
        <el-scrollbar height="290px" ref="scrollbarRef" always>
          <div ref="innerRef">
            <i v-if="hasMoreMessages" :loading="loading" @click="loadMoreMessages">加载更多消息</i>
          <p  v-for="(item, index) in props.currentMessage" :key="item.id || `temp-${index}`">
            <el-row v-if="item.fromId === currentUserId">
              <el-col :span="22">
                <el-card shadow="never" body-style="padding: 5px;float:right;"style="background-color: #1e6eff;color: white;border: 0px;max-width: 90%;width: fit-content;word-break: break-word;float: right;">
                  <el-text class="mx-1" v-if="item.sendText" style="color: white;">{{ item.sendText }}</el-text>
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
            <el-row v-else justify="end">
              <el-col :span="2">
                <el-image
                  style="width: 40px; height: 40px"
                  :src="userStore.staticImgUrl +groupUser.find(user=> user.onlyId==item.fromId)?.userImg"   
                  show-progress
                  fit="cover"
                  />
                  <!--  -->
              </el-col>
              <el-col :span="22">
                <el-text class="mx-1" size="small">{{ groupUser.find(user=> user.onlyId==item.fromId)?.nickName }}</el-text>
                <el-card  body-style="padding: 5px;"  style="border: 0px;max-width: 90%;width: fit-content;word-break: break-word;">
                  <el-text class="mx-1" v-if="item.sendText">{{ item.sendText }}</el-text>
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
        <el-button type="primary" @click="sendGroupMessage">群消息</el-button>
      </el-col>
    </el-row> -->
    <input-area @send-msg="sendGroupMessage" @upload-file="handleUploadFile"/>
</template>
<script lang="ts" setup>
import { useUserDataStore } from '@/stores/userData';
import { nextTick, onMounted, ref, watch, watchEffect, computed } from 'vue'; // 引入 computed
import InputArea from '../emoji/InputArea.vue';
import { useCurrentMessageStore } from '@/stores/currentMessage';
import { getGroupChatHistory } from '@/api/chat/chat';
import { useChatHistoryStore } from '@/stores/useChatHistory';
// 确保类型已导入
const chatHistoryStore = useChatHistoryStore();
const userStore = useUserDataStore();
const pageSize = ref(12);
const hasMoreMessages = ref(false);
const loading = ref(false);
const loadedMessageIds = ref(new Set<string | number>()); // 明确类型

const props = defineProps<{
  groupId: string;
  groupName: string;
  groupUser: UserBaseInfo[];
  currentMessage: ChatMessage[]; // 直接使用这个 prop
}>();

const emit = defineEmits(['sendMessage', 'upload', 'loadHistory']); // 添加 loadHistory 事件

// --- 移除本地 currentMessage ref ---
// const currentMessage = ref(props.currentMessage);

const innerRef = ref<HTMLDivElement>();
const scrollbarRef = ref();

const fileUrl = useCurrentMessageStore().staticFileUrl;
const groupName = ref(props.groupName);
const groupUser = ref(props.groupUser);
const groupId = ref(props.groupId);
const currentUserId = ref(userStore.get().onlyId);

// --- 修改 watchEffect ---
watchEffect(() => {
  groupName.value = props.groupName;
  groupUser.value = props.groupUser;
  groupId.value = props.groupId;

  // 更新已加载消息ID集合，基于 prop
  if (props.currentMessage) {
    loadedMessageIds.value.clear(); // 每次 prop 更新时重新计算
    props.currentMessage.forEach(msg => {
      if (msg.id) loadedMessageIds.value.add(msg.id);
    });
  }
});

// --- 修改 watch，监听 prop ---
watch(() => props.currentMessage, async (newMessages, oldMessages) => {
  // 仅在消息实际增加时滚动到底部
  if (newMessages && oldMessages && newMessages.length > oldMessages.length) {
     // 检查是否是用户自己滚动到上面查看历史记录
     const isScrolledUp = scrollbarRef.value && scrollbarRef.value.wrapRef.scrollTop < (scrollbarRef.value.wrapRef.scrollHeight - scrollbarRef.value.wrapRef.clientHeight - 50); // 50px 阈值
     if (!isScrolledUp) {
        await nextTick();
        if (innerRef.value && scrollbarRef.value) {
           scrollbarRef.value.setScrollTop(innerRef.value.clientHeight);
        }
     }
  } else if (newMessages && !oldMessages) { // 初始加载或切换聊天
     await nextTick();
     if (innerRef.value && scrollbarRef.value) {
        scrollbarRef.value.setScrollTop(innerRef.value.clientHeight);
     }
  }
}, { deep: true }); // 使用 deep watch

const sendGroupMessage = (msText: string) => {
  emit('sendMessage', msText, null);
}
const handleUploadFile = (res: ApiResponse<FileVo>) => {
  emit('upload', res);
}

// 完全重置状态的函数
const resetChatState = () => {
  hasMoreMessages.value = false;
  loadedMessageIds.value.clear();
  // 基于 prop 更新 loadedMessageIds
  if (props.currentMessage) {
    props.currentMessage.forEach(msg => {
      if (msg.id) loadedMessageIds.value.add(msg.id);
    });
  }
};

// 监听 groupId 的变化，完全重置状态
watch(() => props.groupId, (newGroupId, oldGroupId) => {
  if (newGroupId !== oldGroupId) {
    // 不再清空loadedMessageIds，改用chatHistoryStore管理
    nextTick(() => {
      checkHistoryMessages();
    });
  }
}, { immediate: true });


// 检查是否有历史消息
const loadMoreMessages = async () => {
  if (loading.value) return;

  loading.value = true;
  try {
    const currentPage = chatHistoryStore.getCurrentPage(groupId.value);
    
    const res = await getGroupChatHistory({
      groupId: groupId.value,
      page: currentPage,
      size: pageSize.value
    });
    console.log("加载历史消息 page:", currentPage, res.data);

    if (res.code === "200" && res.data && res.data.length > 0) {
      // 过滤掉已加载的消息
      const newMessages = res.data.filter((msg: ChatMessage) => 
        !chatHistoryStore.isMessageLoaded(groupId.value, msg)
      );

      if (newMessages.length > 0) {
        // 标记消息为已加载
        newMessages.forEach((msg: ChatMessage) => {
          chatHistoryStore.markMessageLoaded(groupId.value, msg);
        });

        // 触发事件，让父组件处理合并
        emit('loadHistory', newMessages);
        
        // 更新页码
        chatHistoryStore.setCurrentPage(groupId.value, currentPage + 1);
        console.log("更新页码:", chatHistoryStore.getCurrentPage(groupId.value));
      }

      // 如果返回的消息数量小于请求的大小，说明没有更多历史消息了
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

// 修改 checkHistoryMessages 函数
const checkHistoryMessages = async () => {
  try {
    // 查询第一页确认是否有历史消息
    const firstPageRes = await getGroupChatHistory({
      groupId: groupId.value,
      page: 1,
      size: 1
    });

    hasMoreMessages.value = !!(firstPageRes.code === "200" && 
                             firstPageRes.data && 
                             firstPageRes.data.length > 0);
                             
    // 如果需要，也可以在这里做更复杂的判断
  } catch (error) {
    console.error('检查历史消息失败', error);
    hasMoreMessages.value = false;
  }
};

// 组件挂载时检查历史消息
onMounted(() => {
  resetChatState();
  checkHistoryMessages();
});
</script>