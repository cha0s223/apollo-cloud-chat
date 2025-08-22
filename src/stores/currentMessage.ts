import { defineStore } from "pinia";
import { ref } from "vue";

export const useCurrentMessageStore = defineStore('currentMessage', () => {
    const messageString= sessionStorage.getItem("userCurrentMessage");
    const message = ref<ChatMessage[] | null>(JSON.parse(messageString));
    const staticFileUrl = "/api/apollo-cloud-chat/uploads/";
    const ws= ref<WebSocket>(null);
    const get = (): ChatMessage[] | null => message.value;
    const set = (newMessage: ChatMessage[]): void => {
        sessionStorage.setItem("userCurrentMessage", JSON.stringify(newMessage));
        message.value = newMessage;
    };
    const add = (newMessage: ChatMessage): void => {
        if (message.value) {
            message.value.push(newMessage);
        } else {
            message.value = [newMessage];
        }
        sessionStorage.setItem("userCurrentMessage", JSON.stringify(message.value));
    }
    const remove = (): void => {
        message.value = null;
        sessionStorage.removeItem("userCurrentMessage");
    };
    return { get, set, remove,add ,staticFileUrl,ws};
});