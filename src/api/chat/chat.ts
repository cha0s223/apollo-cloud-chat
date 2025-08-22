import { useTokenStore } from "@/stores/token";
import service from "@/utils/service";

const baseURL="/apollo-cloud-chat/chat";

let token="";
function init(){
    token = useTokenStore().get();
}

// export const uploadFile = async (file: File,onlyId:string): Promise<ApiResponse<FileVo>> => {
//   init();
//   const formData = new FormData();
//   formData.append("file", file);
//   formData.append("onlyId", onlyId);
//   return service.post(`${baseURL}/uploadFile`, formData, {
//     headers: {
//       token: token,
//       "Content-Type": "multipart/form-data",
//     },
//   });
// }

export const getPrivateChatHistory = async (params: PrivateChatHistoryDao): Promise<ApiResponse<ChatMessage[]>> => {
  init();
  return service.post(
    `${baseURL}/history/private`, 
    params,
    {
    headers: {
      token: token,
    }
  });
}

export const getGroupChatHistory = async (params: GroupChatHistoryDao): Promise<ApiResponse<ChatMessage[]>> => {
  init();
  return service.post(
    `${baseURL}/history/group`, 
    params,
    {
    headers: {
      token: token,
    }
  });
}