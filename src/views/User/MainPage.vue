<template>

<div class="main-page">
    <el-row>
        <el-col :span="1">
            <UserMenu>
            </UserMenu>
        </el-col>
        <el-col :offset="1" :span="22" v-if="wsConnected">
            <RouterView name="MainAsideBar">
            </RouterView>
            <el-row style="height: 100%;">
                <RouterView name="MainBar">
                </RouterView>
            </el-row>
        </el-col>
        <el-col :offset="1" :span="22" v-else>
          <el-skeleton :rows="10" animated />
        </el-col>
    </el-row>
</div>

</template>
<script setup lang="ts">

import UserMenu from '@/components/user/UserMenu.vue';
import { useCurrentMessageStore } from '@/stores/currentMessage';
import { useTokenStore } from '@/stores/token';
import { useUserDataStore } from '@/stores/userData';
import { ElMessage } from 'element-plus';
import { onMounted, onUnmounted, ref } from 'vue';
import { useRouter } from 'vue-router';


const originMessage = ref<ChatMessage[]>(useCurrentMessageStore().get()||[]);
// websocket连接
let ws: WebSocket | null = null;
const wsConnected = ref(false);

const userStore = useUserDataStore();
const tokenStore = useTokenStore();
const messageStore = useCurrentMessageStore();
const router = useRouter(); // 获取 router 实例

// --- 心跳和重连相关状态 ---
const HEARTBEAT_INTERVAL = 30 * 1000; // 30秒发送一次心跳
const HEARTBEAT_TIMEOUT = 10000;  // 10秒内没收到响应则认为超时
let heartbeatIntervalId: number | null = null;
let heartbeatTimeoutId: number | null = null;

const MAX_RETRIES = 5; // 最大重连次数
const RETRY_DELAY_BASE = 2000; // 基础重连延迟（毫秒）
let retryCount = 0;
let reconnectTimeoutId: number | null = null;


function connectWebSocket() {
  // ... (清理逻辑不变) ...
  clearWebSocket();
  clearHeartbeatTimers();
  if (reconnectTimeoutId) clearTimeout(reconnectTimeoutId);

  const token = tokenStore.get();
  const userId = userStore.get().onlyId;

  if (!token || !userId) {
    console.error("Token 或 UserID 不存在，无法连接 WebSocket");
    return;
  }

  console.log(`尝试连接 WebSocket... (第 ${retryCount + 1} 次)`);
  const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
  const host = window.location.host;
  const wsUrl = `/api/apollo-cloud-chat/ws` //`${protocol}//${host}/api/apollo-cloud-chat/ws`;

  try {
    ws = new WebSocket(wsUrl, [token, userId]);
    messageStore.ws = ws;

    ws.onopen = () => {
      console.log("WebSocket 已连接");
      wsConnected.value = true;
      retryCount = 0;
      startHeartbeat();
    };

    ws.onmessage = (event) => {
      // 收到任何消息都表示连接可能正常，重置心跳超时
      // 但具体是否有效，需要看心跳结果
      try {
        const message:ChatMessage = JSON.parse(event.data);
        // --- 处理心跳校验结果 ---
        // --- 处理心跳校验结果 ---
    if (message.type === 'heartbeat_result') {
      // 收到心跳结果，清除超时定时器
      if (heartbeatTimeoutId) {
        clearTimeout(heartbeatTimeoutId);
        heartbeatTimeoutId = null;
        // console.log("心跳响应已收到，清除超时检测定时器。");
      }

      if (message.sendText === 'valid') {
        // console.log("心跳 Token 校验有效");
      } else {
        console.error("心跳 Token 校验无效或已过期:", message.sendText || "未知原因");
        ElMessage.error(`登录状态已过期: ${message.sendText || '请重新登录'}`);
        clearHeartbeatTimers();
        ws?.close(4001, "Token invalid or expired by server");
        logoutAndRedirect();
      }
      return; // 处理完心跳结果，不再执行后续逻辑
    }
        // --- 处理其他业务消息 ---
        // --- End 处理心跳校验结果 ---

        // --- 处理其他业务消息 ---
        const currentUserId = userStore.get().onlyId;
        const currentMessages = messageStore.get() || [];

        if (message.type === "system_message") {
          ElMessage.warning(message.sendText);
        } else if (message.type === "establish_message") {
          useCurrentMessageStore().ws = ws;
          wsConnected.value = true;
        } else if (message.type === "message_receipt") {
      // --- 消息回执/好友消息 处理 ---
      const parts = message.id.split("split");
      if (parts.length !== 2) {
        console.error("无效的消息回执ID格式:", message.id);
        // 如果不是标准回执格式，可能就是普通消息ID，尝试按普通消息处理
        handleNormalMessage(message, currentUserId, currentMessages);
        return;
      }
      const msgNewId = parts[0];
      const msgOldId = parts[1]; // 原始临时ID（时间戳）

      // 1. 判断是自己发送的回执，还是收到的好友消息
      if (message.fromId === currentUserId) {
        // --- 自己发送的消息的回执 ---
        console.log(`处理自己的消息回执 - 新ID: ${msgNewId}, 原ID: ${msgOldId}`);
        const msgIndex = currentMessages.findIndex(msg =>
          msg.type === "send" && String(msg.id) === String(msgOldId)
        );

        if (msgIndex !== -1) {
          const updatedMessages = [...currentMessages];
          updatedMessages[msgIndex] = {
            ...updatedMessages[msgIndex], // 保留原消息内容
            id: msgNewId,                 // 更新为正式ID
            type: "normal"                // 状态改为普通
          };
          useCurrentMessageStore().set(updatedMessages); // 更新Store
          originMessage.value = updatedMessages;       // 更新本地引用
          console.log(`消息回执处理完成，ID ${msgOldId} -> ${msgNewId}`);
        } else {
          console.warn(`未找到要替换的临时消息，原ID: ${msgOldId}`);
           const alreadyProcessedIndex = currentMessages.findIndex(msg => String(msg.id) === String(msgNewId));
           if(alreadyProcessedIndex !== -1) {
               console.warn(`消息可能已被错误处理，新ID ${msgNewId} 已存在。`);
           }
        }
      } else {
        // --- 收到好友发送的消息 (以 message_receipt 形式) ---
        console.log(`收到好友消息 (类型为message_receipt)，来自: ${message.fromId}, 正式ID: ${msgNewId}`);
        // 检查此消息是否已存在 (使用正式ID msgNewId)
        const messageExists = currentMessages.some(msg => String(msg.id) === String(msgNewId) && msg.type !== 'send');
        if (messageExists) {
          console.log(`好友消息ID ${msgNewId} 已存在，忽略重复消息。`);
          return;
        }

        // 构造要添加的消息对象，使用正式ID
        const receivedMessage = {
            ...message, // 使用服务器发来的消息内容
            id: msgNewId, // 确保使用正式ID
            type: "normal" // 确保类型是普通
        };

        // 添加到Store和本地
        console.log(`添加好友消息，ID: ${receivedMessage.id}`);
        useCurrentMessageStore().add(receivedMessage);
        originMessage.value = useCurrentMessageStore().get() || [];
      }
    } else {
      // --- 处理其他类型的普通消息 (例如群聊消息) ---
      handleNormalMessage(message, currentUserId, currentMessages);
    }
        // --- End 处理其他业务消息 ---

      } catch (e) {
        console.error("处理WebSocket消息时出错:", e, "原始数据:", event.data);
      }
      
    };

    ws.onclose = (event) => {
      console.log(`WebSocket 连接关闭: Code=${event.code}, Reason=${event.reason}`);
      wsConnected.value = false;
      clearHeartbeatTimers();
      messageStore.ws = null;

      // 根据关闭代码判断
      if (event.code === 1000 || event.code === 1001) {
        console.log("WebSocket 正常关闭，不重连。");
      } else if (event.code === 4001) { // 服务器因Token无效主动关闭
         console.error(`服务器因Token无效或过期主动断开连接: ${event.reason}`);
         // 确保用户已被提示并执行登出（可能在收到 heartbeat_result 时已处理）
         if (!router.currentRoute.value.path.includes('/login')) { // 避免重复提示或跳转
             ElMessage.error(`连接已断开: ${event.reason || '请重新登录'}`);
             logoutAndRedirect();
         }
      }
      else {
        console.log("WebSocket 异常关闭，尝试重连...");
        scheduleReconnect();
      }
    };

    ws.onerror = (error) => {
      console.error("WebSocket 发生错误:", error);
    };

  } catch (error) {
    console.error("创建 WebSocket 连接失败:", error);
    scheduleReconnect();
  }
}
// --- 心跳相关函数 ---
function startHeartbeat() {
  console.log("开始心跳检测...");
  clearHeartbeatTimers();

  heartbeatIntervalId = window.setInterval(() => {
    if (ws && ws.readyState === WebSocket.OPEN) {
      const token = tokenStore.get();
      if (!token) {
        console.error("无法发送心跳：Token 不存在。执行登出。"); // 更明确的日志
        // ws.close(4001, "Token not found"); // logoutAndRedirect 会调用 clearWebSocket，其中包含 close
        logoutAndRedirect();
        return;
      }
      console.log("准备发送心跳包...");
      const heartbeatMessage:ChatMessage = {
        id: Date.now().toString(),
        fromId: null,
        toId: userStore.get().onlyId,
        type: 'heartbeat',
        sendText: token,
        isGroup: null,
        fileName: null,
        fileUrl: null,
        fileSize: null,
        sendTime: new Date().toISOString().slice(0, 19)
      };
      try {
        const jsonHeartbeatMessage = JSON.stringify(heartbeatMessage);
        ws.send(jsonHeartbeatMessage);
  
        // 确保在这里调用resetHeartbeatTimeout
        resetHeartbeatTimeout();
        } catch (sendError) {
      console.error("发送心跳包时发生错误:", sendError);
        // 错误处理...
      }
    } else {
      console.warn("WebSocket 未连接或状态异常，无法发送心跳。当前状态:", ws ? ws.readyState : 'ws is null');
      if (!wsConnected.value) {
         scheduleReconnect();
      }
    }
  }, HEARTBEAT_INTERVAL);
}

function resetHeartbeatTimeout() {
  // 先清除可能存在的旧计时器
  if (heartbeatTimeoutId) {
    console.log("清除旧的心跳超时计时器:", heartbeatTimeoutId);
    clearTimeout(heartbeatTimeoutId);
    heartbeatTimeoutId = null;
  }
  
  // 记录当前时间，用于调试
  // console.log("设置新的心跳超时计时器, 当前时间:", new Date().toISOString(), 
  //            "超时时间(ms):", HEARTBEAT_TIMEOUT,
  //            "ws状态:", ws ? ws.readyState : 'ws is null');
  
  // 创建一个引用以保存this的超时ID
  const timeoutRef = { id: null };
  
  timeoutRef.id = window.setTimeout(() => {
    // 确保这个超时回调是最新设置的那个
    if (heartbeatTimeoutId === timeoutRef.id) {
      console.warn("心跳响应超时，认为连接已断开。当前时间:", new Date().toISOString(),
                 "ws状态:", ws ? ws.readyState : 'ws is null');
                 
      if (ws && ws.readyState === WebSocket.OPEN) {
        try {
          ws.close(4008, "Client detected heartbeat timeout");
        } catch (error) {
          console.error("关闭WebSocket连接时出错:", error);
          // 出错时也尝试重连
          scheduleReconnect();
        }
      } else if (!ws || ws.readyState !== WebSocket.OPEN) {
        console.log("心跳超时，但ws不是OPEN状态，直接重连");
        scheduleReconnect();
      }
      
      // 清空heartbeatTimeoutId，避免重复处理
      heartbeatTimeoutId = null;
    } else {
      console.log("忽略过期的心跳超时回调");
    }
  }, HEARTBEAT_TIMEOUT);
  
  // 保存超时ID
  heartbeatTimeoutId = timeoutRef.id;
}

function clearHeartbeatTimers() {
  if (heartbeatIntervalId) clearInterval(heartbeatIntervalId);
  if (heartbeatTimeoutId) clearTimeout(heartbeatTimeoutId);
  heartbeatIntervalId = null;
  heartbeatTimeoutId = null;
}
// --- End 心跳相关函数 ---

// --- 重连相关函数 (保持不变) ---
function scheduleReconnect() {
    // ... (之前的逻辑) ...
    if (retryCount >= MAX_RETRIES) {
        console.error(`已达到最大重连次数 (${MAX_RETRIES})，停止重连。`);
        ElMessage.error("无法连接到服务器，请检查网络或刷新页面。");
        return;
    }
    if (reconnectTimeoutId) clearTimeout(reconnectTimeoutId);
    retryCount++;
    const delay = RETRY_DELAY_BASE * Math.pow(1.5, retryCount - 1);
    console.log(`${(delay / 1000).toFixed(1)} 秒后尝试重新连接 (第 ${retryCount} 次)...`);
    reconnectTimeoutId = window.setTimeout(() => {
        connectWebSocket();
    }, delay);
}

function clearWebSocket() {
    // ... (之前的逻辑) ...
    if (ws) {
        ws.onopen = null; ws.onmessage = null; ws.onclose = null; ws.onerror = null;
        if (ws.readyState === WebSocket.OPEN || ws.readyState === WebSocket.CONNECTING) {
            console.log("清理旧的 WebSocket 连接...");
            ws.close(1000, "Client initiated cleanup");
        }
        ws = null; messageStore.ws = null;
    }
    wsConnected.value = false;
}
// --- End 重连相关函数 ---

// --- 登出逻辑 ---
function logoutAndRedirect() {
  console.log("执行登出操作...");
  // 1. 清理 Token 和用户信息
  tokenStore.remove();
  userStore.remove(); // 假设 userStore 也有 remove 方法
  messageStore.remove(); // 清理消息
  // 2. 清理 WebSocket 和定时器
  clearWebSocket();
  clearHeartbeatTimers();
  if (reconnectTimeoutId) clearTimeout(reconnectTimeoutId);
  // 3. 跳转到登录页
  router.push('/login'); // 确保你的登录路由是 '/login'
}


function handleNormalMessage(message: ChatMessage, currentUserId: string, currentMessages: ChatMessage[]) {
    // 1. 检查是否是自己发送的消息的回显 (防御性)
    if (message.fromId === currentUserId) {
        const tempMsgExists = currentMessages.some(msg =>
            msg.type === "send" &&
            msg.fromId === message.fromId &&
            msg.toId === message.toId &&
            msg.sendText === message.sendText &&
            Math.abs(new Date(msg.sendTime).getTime() - new Date(message.sendTime).getTime()) < 5000
        );
        if (tempMsgExists) {
            console.log("收到自己发送消息的回显(非回执)，但临时消息已存在，忽略。", message);
            return;
        } else {
            console.warn("收到自己发送的消息(非回执)，但无对应临时消息，按新消息处理:", message);
        }
    }

    // 2. 检查消息是否已存在 (通过ID判断)
    const messageExists = currentMessages.some(msg => String(msg.id) === String(message.id) && msg.type !== 'send');
    if (messageExists) {
      console.log(`普通消息ID ${message.id} 已存在，忽略重复消息。`);
      return;
    }

    // 3. 添加接收到的新消息 (通常是群聊消息)
    console.log(`添加普通消息 (非好友message_receipt)，来自: ${message.fromId}, ID: ${message.id}`);
    message.type = "normal"; // 确保类型正确
    useCurrentMessageStore().add(message);
    originMessage.value = useCurrentMessageStore().get() || [];
}
onMounted(() => { connectWebSocket(); });
onUnmounted(() => {
  console.log("组件卸载，清理 WebSocket 和定时器");
  clearWebSocket();
  clearHeartbeatTimers();
  if (reconnectTimeoutId) clearTimeout(reconnectTimeoutId);
  // messageStore.remove(); // 根据需要决定是否在卸载时清理消息
});

// onMounted(() => {
//   // 根据需求调整WebSocket服务地址，可以加查询参数传递当前用户信息
//   const token=useTokenStore().get();
//   console.log(token,userStore.get().onlyId)
//   ws = new WebSocket(`/api/apollo-cloud-chat/ws`,[token,userStore.get().onlyId]);
//   ws.onopen = () => {
//     console.log("WebSocket 已连接");
//     // 可选：发送连接初始化信息给后台
//     // ws?.send(JSON.stringify({ type: "init", userId: currentUserId }));
    
//   }

//   ws.onmessage = (event) => {
//   try {
//     const message = JSON.parse(event.data);
//     console.log("WebSocket收到消息:", message);
//     const currentUserId = userStore.get().onlyId;
//     const currentMessages = useCurrentMessageStore().get() || []; // 获取当前store中的消息

//     if (message.type === "system_message") {
//       ElMessage.warning(message.sendText);
//     } else if (message.type === "establish_message") {
//       useCurrentMessageStore().ws = ws;
//       wsConnected.value = true;
//     } else if (message.type === "message_receipt") {
//       // --- 消息回执/好友消息 处理 ---
//       const parts = message.id.split("split");
//       if (parts.length !== 2) {
//         console.error("无效的消息回执ID格式:", message.id);
//         // 如果不是标准回执格式，可能就是普通消息ID，尝试按普通消息处理
//         handleNormalMessage(message, currentUserId, currentMessages);
//         return;
//       }
//       const msgNewId = parts[0];
//       const msgOldId = parts[1]; // 原始临时ID（时间戳）

//       // 1. 判断是自己发送的回执，还是收到的好友消息
//       if (message.fromId === currentUserId) {
//         // --- 自己发送的消息的回执 ---
//         console.log(`处理自己的消息回执 - 新ID: ${msgNewId}, 原ID: ${msgOldId}`);
//         const msgIndex = currentMessages.findIndex(msg =>
//           msg.type === "send" && String(msg.id) === String(msgOldId)
//         );

//         if (msgIndex !== -1) {
//           const updatedMessages = [...currentMessages];
//           updatedMessages[msgIndex] = {
//             ...updatedMessages[msgIndex], // 保留原消息内容
//             id: msgNewId,                 // 更新为正式ID
//             type: "normal"                // 状态改为普通
//           };
//           useCurrentMessageStore().set(updatedMessages); // 更新Store
//           originMessage.value = updatedMessages;       // 更新本地引用
//           console.log(`消息回执处理完成，ID ${msgOldId} -> ${msgNewId}`);
//         } else {
//           console.warn(`未找到要替换的临时消息，原ID: ${msgOldId}`);
//            const alreadyProcessedIndex = currentMessages.findIndex(msg => String(msg.id) === String(msgNewId));
//            if(alreadyProcessedIndex !== -1) {
//                console.warn(`消息可能已被错误处理，新ID ${msgNewId} 已存在。`);
//            }
//         }
//       } else {
//         // --- 收到好友发送的消息 (以 message_receipt 形式) ---
//         console.log(`收到好友消息 (类型为message_receipt)，来自: ${message.fromId}, 正式ID: ${msgNewId}`);
//         // 检查此消息是否已存在 (使用正式ID msgNewId)
//         const messageExists = currentMessages.some(msg => String(msg.id) === String(msgNewId) && msg.type !== 'send');
//         if (messageExists) {
//           console.log(`好友消息ID ${msgNewId} 已存在，忽略重复消息。`);
//           return;
//         }

//         // 构造要添加的消息对象，使用正式ID
//         const receivedMessage = {
//             ...message, // 使用服务器发来的消息内容
//             id: msgNewId, // 确保使用正式ID
//             type: "normal" // 确保类型是普通
//         };

//         // 添加到Store和本地
//         console.log(`添加好友消息，ID: ${receivedMessage.id}`);
//         useCurrentMessageStore().add(receivedMessage);
//         originMessage.value = useCurrentMessageStore().get() || [];
//       }
//     } else {
//       // --- 处理其他类型的普通消息 (例如群聊消息) ---
//       handleNormalMessage(message, currentUserId, currentMessages);
//     }
//   } catch (e) {
//     console.error("处理WebSocket消息时出错:", e, "原始数据:", event.data);
//   }
// };


//   ws.onclose = () => {
//     console.log("WebSocket 连接关闭");
//     wsConnected.value = false;
//   }
//   ws.onerror = (error) => {
//     console.error("WebSocket 错误", error);
//   }
  
// });

// onUnmounted(() => {
//   ws?.close();
//   useCurrentMessageStore().remove();
// });

  // ws.onmessage = (event) => {
  //   try {
  //     const message:ChatMessage = JSON.parse(event.data);
  //     console.log(message)
  //     if(message.type=="system_message"){    //message.fromId.indexOf("系统提示")!=-1
  //       ElMessage.warning(message.sendText);
  //     }else if(message.type=="establish_message"){
  //       useCurrentMessageStore().ws =ws;
  //       wsConnected.value = true;
  //     }else if(message.type=="message_receipt"){
  //       const msgNewId= message.id.split("split")[0];
  //       const msgOldId= message.id.split("split")[1];
        
  //       const msgIndex=originMessage.value.findIndex((msg)=>msg.id==msgOldId);
  //       if(msgIndex!==-1){
  //         originMessage.value[msgIndex].id=msgNewId;
  //         originMessage.value[msgIndex].sendText=message.sendText;
  //         originMessage.value[msgIndex].type=message.type;
  //         useCurrentMessageStore().set(originMessage.value);
  //       }
  //     }
  //     else{
  //       originMessage.value.push(message);
  //       useCurrentMessageStore().set(originMessage.value);
  //     }
  //     console.log(useCurrentMessageStore().get())
  //   } catch (e) {
  //     console.error("错误的消息格式", e);
  //   }
  // }
</script>
<style scoped>
.main-page {
    position: absolute;
    top: 20%;
    left: 10%;
    height: 100%;
    width: 100%;
    max-height: 470px;
    max-width: 1000px;

}
/* .el-row{

display:flex;

flex-wrap: wrap; 

} */

/* .el-menu-vertical > .el-menu-item:nth-child(1) {
  margin-bottom: auto;
} */
</style>