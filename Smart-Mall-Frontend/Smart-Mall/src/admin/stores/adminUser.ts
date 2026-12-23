// import { defineStore } from 'pinia';

// interface AdminUserInfo {
//   id: number;
//   username: string;
//   nickname: string;
//   avatar: string;
//   roleCodes: string[];
//   permissions: string[];
// }

// interface AdminRequestType {
//   token: string;
//   roleCodes: string[];
//   permissions: string[];
// }

// export const useAdminUserInfoStore = defineStore('adminUser', {
//   state: () => ({
//     adminUserInfo: {
//       id: 0,
//       username: '',
//       nickname: '',
//       avatar: '',
//       roleCodes: [],
//       permissions: []
//     } as AdminUserInfo,
//     adminRequestInfo: {
//       token: '',
//       roleCodes: [],
//       permissions: []
//     } as AdminRequestType
//   }),
//   actions: {
//     setAdminUserInfo(userInfo: AdminUserInfo) {
//       this.adminUserInfo = userInfo;
//     },
//     removeAdminUserInfo() {
//       this.adminUserInfo = {
//         id: 0,
//         username: '',
//         nickname: '',
//         avatar: '',
//         roleCodes: [],
//         permissions: []
//       };
//       this.adminRequestInfo = {
//         token: '',
//         roleCodes: [],
//         permissions: []
//       };
//     },
//     changeInfoToStore(userInfo: AdminUserInfo) {
//       this.adminUserInfo = userInfo;
//       this.adminRequestInfo = {
//         token: localStorage.getItem('adminToken') || '',
//         roleCodes: userInfo.roleCodes,
//         permissions: userInfo.permissions
//       };
//     }
//   },
//   persist: {
//     // enabled: true,
//     strategies: [
//       {
//         key: 'adminUserInfo',
//         storage: localStorage
//       }
//     ]
//   }
// });

import { defineStore } from 'pinia';

interface AdminUserInfo {
  id: number;
  username: string;
  nickname: string;
  avatar: string;
  roleCodes: string[];
  permissions: string[];
}

interface AdminRequestType {
  token: string;
  roleCodes: string[];
  permissions: string[];
}

export const useAdminUserInfoStore = defineStore('adminUser', {
  state: () => ({
    adminUserInfo: {
      id: 0,
      username: '',
      nickname: '',
      avatar: '',
      roleCodes: [],
      permissions: []
    } as AdminUserInfo,
    adminRequestInfo: {
      token: '',
      roleCodes: [],
      permissions: []
    } as AdminRequestType
  }),
  actions: {
    setAdminUserInfo(userInfo: AdminUserInfo) {
      this.adminUserInfo = { ...userInfo };
    },
    removeAdminUserInfo() {
      this.adminUserInfo = {
        id: 0,
        username: '',
        nickname: '',
        avatar: '',
        roleCodes: [],
        permissions: []
      };
      this.adminRequestInfo = {
        token: '',
        roleCodes: [],
        permissions: []
      };
      // 退出清空token
      localStorage.removeItem('adminToken');
    },
    changeInfoToStore(userInfo: AdminUserInfo) {
      this.adminUserInfo = { ...userInfo };
      this.adminRequestInfo = {
        token: localStorage.getItem('adminToken') || '',
        roleCodes: userInfo.roleCodes,
        permissions: userInfo.permissions
      };
    }
  },
  // 新版持久化配置
  persist: {
    key: 'adminUserInfo',
    storage: localStorage
  }
});
