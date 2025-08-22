import service from "@/utils/service";
import { useTokenStore } from "@/stores/token";

const baseURL="/apollo-cloud-auth/auth";

export const login=async (data: LoginDao):Promise<ApiResponse<string>> =>{
  return service.post(
    `${baseURL}/login`,
    data
  );
}

export const authToken=async ():Promise<ApiResponse<string>> =>{
  const token = useTokenStore().get();
  return service.get(
    `${baseURL}/jwt`,
    {
      headers: {
        token: token
      }
    }
  );
}