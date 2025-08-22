import { defineStore } from "pinia";
import { ref } from "vue";

export const useUserDataStore = defineStore('userData', () => {
    const userDataString= sessionStorage.getItem("userBaseData");
    const userData = ref<UserBaseInfo | null>(JSON.parse(userDataString));
    const staticImgUrl = "/api/apollo-cloud-user/images/";
    const get = (): UserBaseInfo | null => userData.value;
    const set = (newUserData: UserBaseInfo): void => {
        sessionStorage.setItem("userBaseData", JSON.stringify(newUserData));
        userData.value = newUserData;

    };
    const remove = (): void => {
        userData.value = null;
        sessionStorage.removeItem("userBaseData");
    };
    return { get, set, remove,staticImgUrl };
});