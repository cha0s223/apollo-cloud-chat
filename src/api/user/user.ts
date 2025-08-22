import { useTokenStore } from "@/stores/token";
import service from "@/utils/service";

const baseURL="/apollo-cloud-user/user";

let token="";
function init(){
    token = useTokenStore().get();
}

export const getUserBaseInfo=async ():Promise<ApiResponse<UserBaseInfo>> =>{
  init();
  console.log(token);
  return service.get(
    `${baseURL}/getMyBaseInfo`,
    {
        headers: {
            token: token
        }
    }
  );
}

export const getUserFriends=async (params: string):Promise<ApiResponse<UserFriend[]>> =>{
  init();
  return service.get(
    `${baseURL}/getMyFriends/${params}`,
    {
        headers: {
            token: token
        }
    }
  );
}

export const getGroupUsersBaseInfo=async (params: string):Promise<ApiResponse<UserBaseInfo[]>> =>{
  init();
  return service.get(
    `${baseURL}/getGroupUsersBaseInfo/${params}`,
    {
        headers: {
            token: token
        }
    }
  );
}

export const getUserSelectFriend=async (params: UserSelectKeywordDao):Promise<ApiResponse<UserFriend[]>> =>{
  init();
  return service.post(
    `${baseURL}/getMySelectFriends`,
    params,
    {
        headers: {
            token: token
        }
    }
  );
}

export const getUserGroups=async (params: string):Promise<ApiResponse<UserGroupVo[]>> =>{
  init();
  return service.get(
    `${baseURL}/getMyGroups/${params}`,
    {
        headers: {
            token: token
        }
    }
  );
}

export const getSearchUser=async (id:number,keyword:string):Promise<ApiResponse<SearchUserVo[]>> =>{
  init();
  return service.get(
    `${baseURL}/searchUser/${id}/${keyword}`,
    {
        headers: {
            token: token
        }
    }
  );
}

export const getSearchGroup=async (keyword:string):Promise<ApiResponse<SearchGroupVo[]>> =>{
  init();
  return service.get(
    `${baseURL}/searchGroup/${keyword}`,
    {
        headers: {
            token: token
        }
    }
  );
}

export const getUserApply=async (params: string):Promise<ApiResponse<UserApplyVo[]>> =>{
  init();
  return service.get(
    `${baseURL}/getMyApply/${params}`,
    {
        headers: {
            token: token
        }
    }
  );
}

export const getGroupApply=async (params: string):Promise<ApiResponse<UserApplyVo[]>> =>{
  init();
  return service.get(
    `${baseURL}/getGroupApply/${params}`,
    {
        headers: {
            token: token
        }
    }
  );
}

export const addUserApply=async (params: ApplyDao):Promise<ApiResponse<boolean>> =>{
  init();
  return service.post(
    `${baseURL}/addMyApply`,
    params,
    {
        headers: {
            token: token
        }
    }
  );
}

export const createUserGroup=async (params: UserGroupDao):Promise<ApiResponse<boolean>> =>{
  init();
  return service.post(
    `${baseURL}/createMyGroup`,
    params,
    {
        headers: {
            token: token
        }
    }
  );
}

export const addGroupApply=async (params: ApplyGroupDao):Promise<ApiResponse<boolean>> =>{
  init();
  return service.post(
    `${baseURL}/addGroupApply`,
    params,
    {
        headers: {
            token: token
        }
    }
  );
}

export const confirmUserApply=async (params: UserConfirmDao):Promise<ApiResponse<boolean>> =>{
  init();
  return service.put(
    `${baseURL}/confirmMyApply`,
    params,
    {
        headers: {
            token: token
        }
    }
  );
}

export const confirmGroupApply=async (params: GroupConfirmDao):Promise<ApiResponse<boolean>> =>{
  init();
  return service.put(
    `${baseURL}/confirmGroupApply`,
    params,
    {
        headers: {
            token: token
        }
    }
  );
}

export const getMyFriendsDetail=async (params: string):Promise<ApiResponse<UserFriendDetailVo>> =>{
  init();
  return service.get(
    `${baseURL}/getMyFriendsDetail/${params}`,
    {
        headers: {
            token: token
        }
    }
  );
}

export const getUserAllInfo=async (params: number):Promise<ApiResponse<UserAllInfo>> =>{
  init();
  return service.get(
    `${baseURL}/getMyAllInfo/${params}`,
    {
        headers: {
            token: token
        }
    }
  );
}

export const updateUserAllInfo=async (params: UserAllInfoDao):Promise<ApiResponse<string>>=>{
  init();
  return service.put(
    `${baseURL}/updateMyAllInfo`,
    params,
    {
      headers: {
          token: token
      }
    }
  );
}

// export function uploadUserAvatar(params: UploadImgDao){
//   init();
//   return service.post(
//     `${baseURL}/uploadImg`,
//     {
//         id: params.id,
//         file: params.file
//     },
//     {
//         headers: {
//             token: token,
//             'Content-Type': 'multipart/form-data; charset=UTF-8'
//         },
//     }
//   );
// }