import { defineStore } from "pinia";
import { ref } from "vue";

// 商家用户信息类型
export type MerchantInfo = {
    id: string,
    token: string, // 商家登录令牌
    username: string,
    email: string,
    phone: string,
    nickname: string,
    avatar: string, // 头像地址
    gender: number,
    birthday: string,
    status: number,
    createTime: string,
    lastLoginTime: string,
    roleCodes: string[],
    merchantName: string,
    merchantId: string
}

// 发起请求/接收请求时接收的类型
export type MerchantRequestType = {
    id: string,
    token: string, // 商家登录令牌
    username: string,
    email: string,
    phone: string,
    nickname: string,
    avatar: string, // 头像地址
    gender: number,
    birthday: string,
    status: number,
    createTime: string,
    lastLoginTime: string,
    roleCodes: string[],
    merchantName: string,
    merchantId: string
};

export const useMerchantInfoStore = defineStore('merchantInfo', () => {
    const merchantInfo = ref<MerchantInfo>({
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
        roleCodes: [],
        merchantName: '',
        merchantId: ''
    });

    const requestInfo = ref<MerchantRequestType>({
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
        roleCodes: [],
        merchantName: '',
        merchantId: ''
    });

    // 设置商家用户信息
    const setMerchantInfo = (info: Partial<MerchantInfo>) => {
        merchantInfo.value = { ...merchantInfo.value, ...info };
    };

    // 设置请求信息
    const setRequestInfo = (info: Partial<MerchantRequestType>) => {
        requestInfo.value = { ...requestInfo.value, ...info };
    };

    // 将信息存储到store
    const changeInfoToStore = (info: MerchantRequestType) => {
        setMerchantInfo(info);
        setRequestInfo(info);
    };

    // 移除商家用户信息
    const removeMerchantInfo = () => {
        merchantInfo.value = {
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
            roleCodes: [],
            merchantName: '',
            merchantId: ''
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
            roleCodes: [],
            merchantName: '',
            merchantId: ''
        };
    };

    return {
        merchantInfo,
        requestInfo,
        setMerchantInfo,
        setRequestInfo,
        changeInfoToStore,
        removeMerchantInfo
    };
}, {
    persist: {
        key: 'merchantInfo',
        storage: localStorage
    }
});