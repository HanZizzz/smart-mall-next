import request from '../utils/request';
import { useAdminUserInfoStore } from '../stores/adminUser';

// 管理员用户信息类型
interface AdminUserInfo {
    id: string;
    token: string;
    username: string;
    email: string;
    phone: string;
    nickname: string;
    avatar: string;
    gender: number;
    birthday: string;
    status: number;
    createTime: string;
    lastLoginTime: string;
    roleCodes: string[];
}

// 获取用户列表请求参数
export interface GetUsersParams {
    page?: number;
    size?: number;
    keyword?: string;
    status?: number;
    roleCode?: string;
}

export interface CreateAdminUserParams {
    username: string;
    password: string;
    nickname: string;
    email?: string;
    phone: string;
    gender: number;
    birthday?: string;
    status: number;
    roleIds: number[];
}

// 管理员用户服务
const AdminUserService = {
    // 获取用户列表
    async getUsers(params: GetUsersParams = {}): Promise<any> {
        try {
            const response = await request.get('/admin/users', { params });
            return response;
        } catch (error) {
            console.error('获取用户列表失败:', error);
            throw error;
        }
    },

    // 获取所有系统角色
    async getAllRoles(): Promise<any> {
        try {
            const response = await request.get('/admin/roles');
            return response;
        } catch (error) {
            console.error('获取所有角色失败:', error);
            throw error;
        }
    },

    // 创建用户
    async createUser(data: CreateAdminUserParams): Promise<any> {
        try {
            const response = await request.post('/admin/users', data);
            return response;
        } catch (error) {
            console.error('创建用户失败:', error);
            throw error;
        }
    },

    // 更新用户角色
    async updateUserRoles(id: string | number, data: { roleIds: number[] }): Promise<any> {
        try {
            const response = await request.put(`/admin/users/${id}/roles`, data);
            return response;
        } catch (error) {
            console.error('更新用户角色失败:', error);
            throw error;
        }
    },

    // 更新用户状态
    async updateUserStatus(id: string | number, data: { status: number }): Promise<any> {
        try {
            const response = await request.put(`/admin/users/${id}/status`, data);
            return response;
        } catch (error) {
            console.error('更新用户状态失败:', error);
            throw error;
        }
    },

    // 获取指定用户信息
    async getUserById(id: number): Promise<any> {
        try {
            const response = await request.get(`/admin/users/${id}`);
            return response;
        } catch (error) {
            console.error('获取指定用户信息失败:', error);
            throw error;
        }
    },

    // 更新用户基础信息
    async updateUser(id: string | number, data: FormData): Promise<any> {
        try {
            const response = await request.put(`/admin/users/${id}`, data, {
                headers: {
                    'Content-Type': 'multipart/form-data'
                }
            });
            return response;
        } catch (error) {
            console.error('更新用户信息失败:', error);
            throw error;
        }
    },

    // 存储token到本地存储
    storeToken(token: string): void {
        localStorage.setItem('adminToken', token);
    },

    // 获取本地存储的token
    getToken(): string | null {
        return localStorage.getItem('adminToken');
    },

    // 清除本地存储的token
    clearToken(): void {
        localStorage.removeItem('adminToken');
    },

    // 获取当前管理员用户信息并存储到Pinia
    async getCurrentAdminUserInfoAndStore(): Promise<void> {
        try {
            const response = await request.get('/user/curr-user-info');
            console.log("响应管理员信息：", response);
            
            if (response) {
                const adminUserStore = useAdminUserInfoStore();
                // 直接设置管理员用户信息
                adminUserStore.adminUserInfo = response as unknown as {
                    id: number;
                    username: string;
                    nickname: string;
                    avatar: string;
                    roleCodes: string[];
                    permissions: string[];
                };
                console.log('管理员用户信息已成功存储到Pinia');
            } else {
                throw new Error('获取管理员用户信息响应异常: 缺少必要字段');
            }
        } catch (error) {
            console.error('获取管理员用户信息失败:', error);
            throw error;
        }
    },

    // 清除管理员用户信息
    clearAdminUserInfo(): void {
        const adminUserStore = useAdminUserInfoStore();
        // 重置管理员用户信息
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
        this.clearToken();
        console.log('管理员用户信息已清除');
    }
};

export default AdminUserService;