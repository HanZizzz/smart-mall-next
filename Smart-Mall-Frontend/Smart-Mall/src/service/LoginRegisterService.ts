import request from '@/utils/request';
import { useLoginStore } from '@/stores/login';
import UserService from '@/service/UserService';

// 登录请求参数类型
interface LoginParams {
    account: string;
    password: string;
}

// 登录响应结果类型
interface LoginResult {
    // token?: string;
    body?: {
        token?: string;
        [key: string]: any;
    };
    [key: string]: any;
}

// 预注册请求参数类型
interface PreRegisterParams {
    username: string;
    password: string;
    email: string;
    phone: string;
    nickname: string;
    gender: number;
    birthday: string;
    roleCodes: string[];
}

// 注册请求参数类型
interface RegisterParams {
    email: string;
    code: string;
}

// 注册响应结果类型
interface RegisterResult {
    headers: any;
    body: any;
    statusCode: string;
    statusCodeValue: number;
}

// 用户登录
const doLogin = async (account: string, password: string): Promise<LoginResult> => {
    try {
        const loginResult = await request.post<LoginResult>('/auth/login', {
            account,
            password
        }) as unknown as LoginResult;

        // console.log('登录结果:', loginResult);

        // 登录成功后存储用户信息和token
        if (loginResult && (loginResult.token || loginResult.body?.token)) {
            // console.log('登录成功，开始存储token和用户信息');
            // 先存储token
            const token = loginResult.token || loginResult.body?.token;
            if (token) {
                UserService.storeToken(token);
            }
            
            // 然后获取并存储用户信息
            await UserService.getCurrentUserInfoAndStore();
            // console.log('用户信息已成功存储到Pinia');
        }

        return loginResult;
    } catch (error) {
        console.error('登录失败:', error);
        throw error;
    }
};

// 退出登录
const doLogout = async (role: string): Promise<any> => {
    try {
        const response = await request.post('/auth/logout') as unknown as any;
        console.log("info:{role}", role);
        

        // 清除用户信息和token
        UserService.clearUserInfo();

        // 清除登录信息
        const loginStore = useLoginStore();
        loginStore.clearLoginInfo();

        return response;
    } catch (error) {
        console.error('退出登录失败:', error);
        throw error;
    }
};

// 用户预注册
const doPreRegister = async (params: PreRegisterParams): Promise<RegisterResult> => {
    try {
        const registerResult = await request.post<RegisterResult>('/auth/pre-register', params) as unknown as RegisterResult;
        return registerResult;
    } catch (error) {
        console.error('预注册失败:', error);
        throw error;
    }
};

// 用户注册
const doRegister = async (params: RegisterParams): Promise<RegisterResult> => {
    try {
        const registerResult = await request.post<RegisterResult>('/auth/register', params) as unknown as RegisterResult;
        return registerResult;
    } catch (error) {
        console.error('注册失败:', error);
        throw error;
    }
};

export { doLogin, doLogout, doPreRegister, doRegister };