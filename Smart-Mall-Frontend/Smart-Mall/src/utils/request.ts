import axios, { AxiosError, } from 'axios';
import type { AxiosInstance, InternalAxiosRequestConfig } from 'axios';
import { useUserInfoStore } from '../stores/user';

// 创建实例
const request: AxiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
request.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    console.log('请求拦截器 - URL:', config.url);
    const userInfoStore = useUserInfoStore()
    // 使用requestInfo中的token
    if (userInfoStore.requestInfo.token) {
      config.headers.Authorization = `Bearer ${userInfoStore.requestInfo.token}`
      console.log('使用requestInfo中的token:', userInfoStore.requestInfo.token);
    }
    return config
  },
  (error: AxiosError) => {
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  (response) => {
    // 直接返回数据
    console.log('响应拦截器返回的数据:', response.data);
    console.log('响应拦截器 - 状态码:', response.status);
    console.log('响应拦截器 - 请求URL:', response.config?.url);
    
    // 检查响应数据中的statusCode字段
    const responseData = response.data;
    if (responseData.statusCode === 'OK' || responseData.statusCodeValue === 200) {
      // 如果API返回成功，返回数据
      return responseData;
    }
    
    // 如果API返回失败，抛出错误
    const error = new Error(responseData.body?.message || responseData.message || 'Request failed') as AxiosError;
    error.response = response as any;
    error.status = responseData.statusCodeValue || 500;
    throw error;
  },
  (error: AxiosError) => {
    // 统一错误处理
    const { response } = error
    
    if (response?.status === 401) {
      // 未授权，清除token并根据路径跳转到对应的登录页
      const userInfoStore = useUserInfoStore()
      userInfoStore.removeUserInfo()
      localStorage.removeItem('token')
      
      const currentPath = window.location.pathname;
      if (currentPath.startsWith('/admin')) {
        if (currentPath !== '/admin/login') window.location.href = '/admin/login'
      } else if (currentPath.startsWith('/merchant')) {
        if (currentPath !== '/merchant/login') window.location.href = '/merchant/login'
      } else {
        if (currentPath !== '/login') window.location.href = '/login'
      }
    }
    
    return Promise.reject(error)
  }
)

export default request


