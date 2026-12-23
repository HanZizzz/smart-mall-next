import { defineStore } from "pinia";
import { ref } from "vue";

// 存储的用户信息类型
export type UserInfo = {
    id: string,
    token: string, // 用户登录令牌
    username: string,
    email: string,
    phone: string,
    nickname: string,
    avatar: string,// 头像地址
    gender: number,
    birthday: string,
    status: number,
    createTime: string,
    lastLoginTime: string,
    roleCodes: string[]
}

// 发起请求/接收请求时接收的类型
export type RequestType = {
    // id: BigInt,
    id: string,
    token: string, // 用户登录令牌
    username: string,
    email: string,
    phone: string,
    nickname: string,
    avatar: string,// 头像地址
    gender: number,
    birthday: string,
    status: number,
    createTime: string,
    lastLoginTime: string,
    roleCodes: string[]
};

export const useUserInfoStore = defineStore('userInfo', () => {
    const userInfo = ref<UserInfo>({
        id: '',
        token: '',
        username: '',
        email: '',
        phone: '',
        nickname: '',
        avatar: '',// 头像地址
        gender: 0,
        birthday: '',
        status: 0,
        createTime: '',
        lastLoginTime: '',
        roleCodes: []
    });

    const requestInfo = ref<RequestType>({
        // id: BigInt(0),
        id: '',
        token: '',
        username: '',
        email: '',
        phone: '',
        nickname: '',
        avatar: '',// 头像地址
        gender: 0,
        birthday: '',
        status: 0,
        createTime: '',
        lastLoginTime: '',
        roleCodes: []
    });

    // 将用户信息存入浏览器
    const setUserInfo = (newUserInfo: UserInfo) => {
        userInfo.value = { ...userInfo.value, ...newUserInfo };
        // 自动转换为requestInfo
        changeInfoToRequest(userInfo.value);
    };

    const removeUserInfo = () => {
        userInfo.value = {
            id: '',
            token: '',
            username: '',
            email: '',
            phone: '',
            nickname: '',
            avatar: '',// 头像地址
            gender: 0,
            birthday: '',
            status: 0,
            createTime: '',
            lastLoginTime: '',
            roleCodes: []
        };
        requestInfo.value = {
            id: '',
            token: '',
            username: '',
            email: '',
            phone: '',
            nickname: '',
            avatar: '',
            gender: 0,
            birthday: '',
            status: 0,
            createTime: '',
            lastLoginTime: '',
            roleCodes: []
        };
    };

    // 将请求获得的信息存储
    const changeInfoToStore = (requestInfo: RequestType) => {
        userInfo.value = {
            ...userInfo.value,
            ...requestInfo
        };
        // 自动转换为requestInfo
        changeInfoToRequest(userInfo.value);
    };

    // 将存储的信息转换成发起请求的信息
    const changeInfoToRequest = (userInfo: UserInfo) => {
        requestInfo.value = {
            id: userInfo.id,
            token: userInfo.token,
            username: userInfo.username,
            email: userInfo.email,
            phone: userInfo.phone,
            nickname: userInfo.nickname,
            avatar: userInfo.avatar,
            gender: userInfo.gender,
            birthday: userInfo.birthday,
            status: userInfo.status,
            createTime: userInfo.createTime,
            lastLoginTime: userInfo.lastLoginTime,
            roleCodes: userInfo.roleCodes
        }
    };

    return {
        userInfo,
        requestInfo,
        setUserInfo,
        changeInfoToStore,
        changeInfoToRequest,
        removeUserInfo,
    };
}, {
    persist: true // 启用数据持久化
});