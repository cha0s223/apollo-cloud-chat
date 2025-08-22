import { defineStore } from 'pinia';
import { ref } from 'vue';

export const useTokenStore = defineStore('token',()=> {
	
    const token = ref<string | null>(sessionStorage.getItem("token"));
    const get = (): string | null => token.value;
	const set = (newToken: string): void => {
		token.value = newToken;
		sessionStorage.setItem("token", newToken);
	};
    const remove = (): void => {
		token.value = null;
		sessionStorage.removeItem("token");
	};
	return { get, set, remove };
});