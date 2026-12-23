import axios, { AxiosError, } from 'axios';
import type { AxiosInstance, InternalAxiosRequestConfig } from 'axios';
import { useMerchantInfoStore } from '../stores/merchant';

// 创建商家专用实例
const merchantRequest: AxiosInstance = axios.create({
  // 开发环境走 Vite 代理，避免浏览器跨域拦截
  baseURL: import.meta.env.DEV ? '' : import.meta.env.VITE_API_BASE_URL,
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
merchantRequest.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    console.log('商家请求拦截器 - URL:', config.url);
    const merchantInfoStore = useMerchantInfoStore()

    // 优先使用 localStorage 中最新 merchantToken，避免命中持久化的旧 requestInfo.token
    const merchantToken = localStorage.getItem('merchantToken');
    const requestToken = merchantInfoStore.requestInfo.token;
    const finalToken = merchantToken || requestToken;

    if (merchantToken && requestToken && merchantToken !== requestToken) {
      merchantInfoStore.setRequestInfo({ token: merchantToken });
    }

    if (finalToken) {
      config.headers.Authorization = `Bearer ${finalToken}`
      console.log('使用商家token:', finalToken);
    } else {
      console.warn('商家请求：未找到有效的商家token');
    }
    return config
  },
  (error: AxiosError) => {
    return Promise.reject(error)
  }
)

// 响应拦截器
merchantRequest.interceptors.response.use(
  (response) => {
    // 直接返回数据
    console.log('商家响应拦截器返回的数据:', response.data);
    console.log('商家响应拦截器 - 状态码:', response.status);
    console.log('商家响应拦截器 - 请求URL:', response.config?.url);
    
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
      // 未授权，清除商家token并根据路径跳转到对应的登录页
      const merchantInfoStore = useMerchantInfoStore()
      merchantInfoStore.removeMerchantInfo()
      localStorage.removeItem('merchantToken')
      
      const currentPath = window.location.pathname;
      if (currentPath.startsWith('/admin')) {
        window.location.href = '/admin/login'
      } else if (currentPath.startsWith('/merchant')) {
        if (currentPath !== '/merchant/login') {
          window.location.href = '/merchant/login'
        }
      } else {
        window.location.href = '/login'
      }
    }
    
    return Promise.reject(error)
  }
)

export default merchantRequest