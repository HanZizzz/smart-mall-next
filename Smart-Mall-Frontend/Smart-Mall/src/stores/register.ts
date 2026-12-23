import {defineStore} from "pinia";
import {ref} from "vue";

export const useRegisterStore = defineStore('register', () => {
    const registerInfo = ref({
        username: '',
        email: '',
        phoneNumber: '',
        password: ''
    }); 

    const setRegisterInfo = (info: 
        { username: string; 
            email: string; 
            phoneNumber: string; 
            password: string 
        }) => {
        registerInfo.value = info;
    }

    const clearRegisterInfo = () => {
        registerInfo.value = {
            username: '',
            email: '',
            phoneNumber: '',
            password: ''
        };
    };

    return {
        registerInfo,
        setRegisterInfo,
        clearRegisterInfo
    };
}, {
    persist: true
});

