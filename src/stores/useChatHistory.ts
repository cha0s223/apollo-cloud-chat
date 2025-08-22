import { defineStore } from 'pinia';
import { ref } from 'vue';

export const useChatHistoryStore = defineStore('chatHistory', () => {
  // 存储每个群组/好友的聊天历史页码
  // key: groupId/userId, value: 当前页码
  const chatHistoryPages = ref<Record<string, number>>({});
  
  // 存储已加载的消息ID (按聊天对象分组)
  // 由于后端返回的消息没有ID，我们用时间戳+发送者ID作为唯一标识
  const loadedMessageKeys = ref<Record<string, Set<string>>>({});

  // 获取当前页码
  const getCurrentPage = (chatId: string): number => {
    return chatHistoryPages.value[chatId] || 1;
  };

  // 设置当前页码
  const setCurrentPage = (chatId: string, page: number): void => {
    chatHistoryPages.value[chatId] = page;
  };

  // 生成消息唯一键
  const generateMessageKey = (message: ChatMessage): string => {
    // 如果消息有id，直接返回
    if (message.id) return String(message.id);
    
    // 没有ID时，使用时间+发送者+内容前10个字符作为唯一标识
    const sendTime = Array.isArray(message.sendTime) 
      ? message.sendTime.join('-')
      : message.sendTime;
    const contentPrefix = (message.sendText || '').substring(0, 10);
    return `${message.fromId}-${sendTime}-${contentPrefix}`;
  };

  // 检查消息是否已加载
  const isMessageLoaded = (chatId: string, message: ChatMessage): boolean => {
    if (!loadedMessageKeys.value[chatId]) {
      loadedMessageKeys.value[chatId] = new Set<string>();
      return false;
    }
    
    const messageKey = generateMessageKey(message);
    return loadedMessageKeys.value[chatId].has(messageKey);
  };

  // 标记消息为已加载
  const markMessageLoaded = (chatId: string, message: ChatMessage): void => {
    if (!loadedMessageKeys.value[chatId]) {
      loadedMessageKeys.value[chatId] = new Set<string>();
    }
    
    const messageKey = generateMessageKey(message);
    loadedMessageKeys.value[chatId].add(messageKey);
  };

  // 重置特定聊天的历史状态
  const resetChatHistory = (chatId: string): void => {
    delete chatHistoryPages.value[chatId];
    delete loadedMessageKeys.value[chatId];
  };

  return {
    getCurrentPage,
    setCurrentPage,
    isMessageLoaded,
    markMessageLoaded,
    resetChatHistory
  };
});