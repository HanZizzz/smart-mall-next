import { useUserInfoStore } from '@/stores/user';
import type { UserInfo, RequestType } from '@/stores/user';
import { getCurrentUserInfo, updateUserInfo as apiUpdateUserInfo } from '@/api/user';

// 用户服务类
class UserService {
    // 获取当前用户信息并存储
    async getCurrentUserInfoAndStore(): Promise<void> {
        try {
            const userData = await getCurrentUserInfo();
            const userStore = useUserInfoStore();

            console.log('getCurrentUserInfo返回的原始数据:', userData);
            
            // 从响应中获取实际数据 - 根据响应拦截器的结构，数据在body字段中
            // 使用类型断言解决 TypeScript 类型错误
            let data = (userData as any)?.body || (userData as any)?.data || userData;
            
            console.log('解析后的用户数据:', data);
            
            // 检查响应是否成功
            if (!data) {
                throw new Error('获取用户信息响应异常: 缺少必要字段');
            }
            
            // 存储用户信息
            userStore.changeInfoToStore({
                id: data.id?.toString() || '',
                token: data.token || userStore.userInfo.token || '',
                username: data.username || '',
                email: data.email || '',
                phone: data.phone || '',
                nickname: data.nickname || '',
                avatar: data.avatar || '',
                gender: data.gender || 0,
                birthday: data.birthday || '',
                status: data.status || 0,
                createTime: data.createTime || '',
                lastLoginTime: data.lastLoginTime || ''
            } as RequestType);
            
            console.log('用户信息已存储到Pinia:', userStore.userInfo);
        } catch (error) {
            console.error('获取用户信息失败:', error);
            throw error;
        }
    }

    // 更新用户信息
    async updateUserInfo(userInfo: Partial<UserInfo>): Promise<void> {
        try {
            const updateData = await apiUpdateUserInfo(userInfo);
            const userStore = useUserInfoStore();
            
            // 从 AxiosResponse 中获取实际数据
            const data = updateData?.data || updateData;
            
            // 使用user store提供的changeInfoToStore方法更新用户信息
            userStore.changeInfoToStore({
                ...userStore.userInfo,
                ...data
            } as RequestType);
        } catch (error) {
            console.error('更新用户信息失败:', error);
            throw error;
        }
    }

    // 存储token
    storeToken(token: string): void {
        localStorage.setItem('token', token);
        const userStore = useUserInfoStore();
        userStore.setUserInfo({
            ...userStore.userInfo,
            token
        });
    }

    // 获取token
    getToken(): string | null {
        return localStorage.getItem('token');
    }

    // 清除用户信息
    clearUserInfo(): void {
        localStorage.removeItem('token');
        const userStore = useUserInfoStore();
        userStore.removeUserInfo();
    }
}

export default new UserService();

