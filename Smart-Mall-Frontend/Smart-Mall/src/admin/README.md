# Admin 架构分离说明

## 架构概述

为了实现user和admin的完全分离，我们创建了独立的admin目录结构，包含以下子目录：

- **service/**：管理员相关的API服务
- **stores/**：管理员状态管理（Pinia）
- **utils/**：管理员工具函数（如request请求）

## 目录结构

```
src/admin/
├── service/
│   └── AdminUserService.ts  # 管理员用户服务
├── stores/
│   └── adminUser.ts          # 管理员状态管理
└── utils/
    └── request.ts            # 管理员请求工具
```

## 关键分离点

1. **状态管理分离**：
   - 使用独立的`useAdminUserInfoStore`替代原有的`useUserInfoStore`
   - 管理员状态存储在独立的Pinia store中

2. **请求工具分离**：
   - 使用独立的`adminRequest`工具
   - 包含独立的请求拦截器和响应拦截器
   - 管理员token独立存储在localStorage的`adminToken`中

3. **服务层分离**：
   - `AdminUserService`从原`src/service/`目录移动到`src/admin/service/`
   - 使用独立的admin请求工具和状态管理

## 使用方法

### 在管理员页面中导入

```typescript
// 导入管理员用户服务
import AdminUserService from '@/admin/service/AdminUserService';

// 导入管理员状态管理
import { useAdminUserInfoStore } from '@/admin/stores/adminUser';

// 导入管理员请求工具
import request from '@/admin/utils/request';
```

### 管理员登录流程

```typescript
// 登录成功后存储管理员信息
const adminUserStore = useAdminUserInfoStore();
adminUserStore.setAdminUserInfo(userInfo);

// 存储管理员token
AdminUserService.storeToken(token);
```

### 管理员退出流程

```typescript
// 清除管理员信息
AdminUserService.clearAdminUserInfo();
```

## 注意事项

1. 管理员和普通用户的状态完全分离，互不影响
2. 管理员请求使用独立的token和拦截器
3. 确保所有管理员相关的页面和组件都使用admin目录下的工具
4. 原有的user目录结构保持不变，继续用于普通用户功能