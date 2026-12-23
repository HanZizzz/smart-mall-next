import merchantRequest from '@/utils/merchantRequest';
import { useMerchantInfoStore } from '@/stores/merchant';

// 商家登录请求参数类型
interface MerchantLoginParams {
    account: string;
    password: string;
}

// 商家登录响应结果类型
interface MerchantLoginResult {
    body?: {
        token?: string;
        [key: string]: any;
    };
    [key: string]: any;
}

// 商家服务类
class MerchantService {
    // 商家登录
    async doMerchantLogin(account: string, password: string): Promise<MerchantLoginResult> {
        try {
            console.log('开始商家登录，账号:', account);
            
            const loginResult = await merchantRequest.post<MerchantLoginResult>('/auth/login', {
                account,
                password
            }) as unknown as MerchantLoginResult;

            console.log('登录接口响应:', loginResult);

            // 登录成功后存储商家token
            if (loginResult && (loginResult.token || loginResult.body?.token)) {
                const token = loginResult.token || loginResult.body?.token;
                console.log('获取到的token:', token);
                
                if (token) {
                    this.storeToken(token);
                    const merchantStore = useMerchantInfoStore();
                    merchantStore.setRequestInfo({ token });
                    merchantStore.setMerchantInfo({ token });
                    console.log('token已存储到localStorage');
                }
                
                // 然后获取并存储商家信息
                await this.getCurrentMerchantInfoAndStore();
                console.log('商家登录成功，信息已存储');
            } else {
                console.warn('登录响应中没有找到token:', loginResult);
            }

            return loginResult;
        } catch (error) {
            console.error('商家登录失败:', error);
            throw error;
        }
    }

    // 获取当前商家信息并存储
    async getCurrentMerchantInfoAndStore(): Promise<void> {
        try {
            const response = await merchantRequest.get<any>('/user/curr-user-info');
            console.log('商家信息接口响应:', response);
            const res = response as any;
            
            // 从响应中获取实际数据
            const userInfo = res.body || res.data || res;
            console.log('解析后的商家信息:', userInfo);
            
            if (userInfo) {
                const merchantStore = useMerchantInfoStore();
                
                // 确保商家信息正确映射到存储
                const merchantInfo = {
                    id: userInfo.id?.toString() || '',
                    token: this.getToken() || '',
                    username: userInfo.username || '',
                    email: userInfo.email || '',
                    phone: userInfo.phone || '',
                    nickname: userInfo.nickname || '',
                    avatar: userInfo.avatar || '',
                    gender: userInfo.gender || 0,
                    birthday: userInfo.birthday || '',
                    status: userInfo.status || 0,
                    createTime: userInfo.createTime || '',
                    lastLoginTime: userInfo.lastLoginTime || '',
                    roleCodes: userInfo.roleCodes || [],
                    merchantName: userInfo.merchantName || '',
                    merchantId: userInfo.merchantId || ''
                };
                
                // 使用changeInfoToStore确保token同时设置到merchantInfo和requestInfo中
                merchantStore.changeInfoToStore(merchantInfo);
                
                console.log('商家信息已成功存储到Pinia:', merchantStore.merchantInfo);
            } else {
                throw new Error('获取商家信息失败：响应数据为空');
            }
        } catch (error) {
            console.error('获取商家信息失败:', error);
            throw error;
        }
    }

    // 存储token
    storeToken(token: string): void {
        localStorage.setItem('merchantToken', token);
    }

    // 获取token
    getToken(): string | null {
        return localStorage.getItem('merchantToken');
    }

    // 清除商家信息
    clearMerchantInfo(): void {
        localStorage.removeItem('merchantToken');
        const merchantStore = useMerchantInfoStore();
        merchantStore.removeMerchantInfo();
    }

    // 检查商家是否登录
    isLoggedIn(): boolean {
        const token = this.getToken();
        const merchantStore = useMerchantInfoStore();
        return !!(token && merchantStore.merchantInfo.id && merchantStore.merchantInfo.id !== '');
    }
}

export default new MerchantService();