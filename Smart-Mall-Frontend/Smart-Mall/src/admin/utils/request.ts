import axios from 'axios';
import { useAdminUserInfoStore } from '../stores/adminUser';

const adminRequest = axios.create({
  // baseURL: import.meta.env.VITE_API_URL,
  baseURL: import.meta.env.VITE_API_BASE_URL,
  timeout: 10000
});

// 请求拦截器
adminRequest.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('adminToken');
    // console.log("管理员token:", token);
    
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// 响应拦截器
adminRequest.interceptors.response.use(
  (response) => {
    const data = response.data;
    console.log("响应：", data);
    if (data.statusCodeValue === 200 || data.statusCode === 'OK') {
      return data.body;
    }
    return Promise.reject(data);
  },
  (error) => {
    const adminUserStore = useAdminUserInfoStore();
    if (error.response?.status === 401) {
      // 直接重置管理员用户信息
      adminUserStore.adminUserInfo = {
        id: 0,
        username: '',
        nickname: '',
        avatar: '',
        roleCodes: [],
        permissions: []
      };
      adminUserStore.adminRequestInfo = {
        token: '',
        roleCodes: [],
        permissions: []
      };
      localStorage.removeItem('adminToken');
      if (window.location.pathname.startsWith('/merchant')) {
        window.location.href = '/merchant/login';
      } else if (!window.location.pathname.startsWith('/admin')) {
        window.location.href = '/login';
      } else if (window.location.pathname !== '/admin/login') {
        window.location.href = '/admin/login';
      }
      
    }
    return Promise.reject(error);
  }
);


export default adminRequest;