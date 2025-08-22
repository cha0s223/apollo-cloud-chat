import router from '@/router';
import axios from 'axios';
import { ElMessage } from 'element-plus'; 

// 创建axios实例
const service = axios.create({
  baseURL: "/api", // api的base_url  process.env.VUE_APP_BASE_API
  timeout: 10000 // 请求超时时间 /1000 秒
});
 
// 请求拦截器
service.interceptors.request.use(
  config => {
    // 可以在这里添加请求头等信息
    // 例如：config.headers['Authorization'] = 'Bearer your-token';
    return config;
  },
  error => {
    // 请求错误处理
    
    console.log(error); // for debug
    Promise.reject(error);
  }
);
 
// 响应拦截器
service.interceptors.response.use(
  response => {
    // 对响应数据做处理，例如只返回data部分
    const res = response.data;
    // 如果返回的状态码为200，说明成功，可以直接返回数据
    
    if (res.code === '200') {
      // console.log(response)
      return res;
      
    } else {
      // 其他状态码都当作错误处理
      // 可以在这里对不同的错误码进行不同处理
      console.log(res)
      if(res.code=="2001"){
        router.push({path: '/login'});
      }
      ElMessage({
        type: 'error',
        message: res.message
      });
      return Promise.reject({
        message: res.message || 'Error',
        status: res.code
      });
    }
  },
  error => {
    // 对响应错误做处理
    console.log('err' + error); // for debug
    return Promise.reject(error);
  }
);

export default service;
