<template>
  <div class="admin-users">
    <!-- 管理员导航栏 -->
    <AdminNavbar />

    <!-- 页面内容 -->
    <!-- 页面标题 -->
    <div class="users-header">
      <h1 class="header-title">用户管理</h1>
      <p class="header-subtitle">管理所有用户信息，包括查看、编辑和禁用用户</p>
    </div>

    <!-- 工具栏 -->
    <div class="users-toolbar">
      <div class="toolbar-left">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索用户名、邮箱、手机号..."
          prefix-icon="Search"
          clearable
          class="search-input"
          size="default"
          @keyup.enter="handleSearch"
        >
          <template #append>
            <el-button :icon="Search" @click="handleSearch" />
          </template>
        </el-input>

        <el-select
          v-model="statusFilter"
          placeholder="用户状态"
          clearable
          class="status-filter"
          style="width: 120px"
          size="default"
        >
          <el-option label="全部" value="" />
          <el-option label="启用" value="active" />
          <el-option label="禁用" value="inactive" />
        </el-select>

        <el-select
          v-model="roleFilter"
          placeholder="用户角色"
          clearable
          class="role-filter"
          style="width: 120px"
          size="default"
        >
          <el-option label="全部" value="" />
          <el-option label="超级管理员" value="super_admin" />
          <el-option label="管理员" value="admin" />
          <el-option label="普通用户" value="user" />
          <el-option label="商家" value="merchant" />
          <el-option label="客服" value="customer_service" />
          <el-option label="仓库管理员" value="warehouse_manager" />
        </el-select>
      </div>

      <div class="toolbar-right">
        <el-button type="info" :icon="Refresh" @click="handleRefresh" :loading="loading">
          刷新
        </el-button>
        <el-button type="primary" :icon="Plus" @click="handleAddUser">
          添加用户
        </el-button>
      </div>
    </div>

    <!-- 用户列表 -->
    <div class="users-table" v-loading="loading">
      <el-table
        v-if="users.length > 0"
        :data="users"
        stripe
        style="width: 100%"
        v-loading="loading"
        :loading="loading"
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="用户头像" width="100" class-name="user-avatar-cell">
          <template #default="{ row }">
            <el-avatar :size="40" :src="getImageUrl(row.avatar)">
              {{ row.username.charAt(0).toUpperCase() }}
            </el-avatar>
          </template>
        </el-table-column>
        <el-table-column
          prop="username"
          label="用户名"
          min-width="150"
          class-name="user-name-cell"
        />
        <el-table-column prop="email" label="邮箱" min-width="200" />
        <el-table-column prop="phone" label="手机号" width="150" />
        <el-table-column prop="roles" label="角色" width="160">
          <template #default="{ row }">
            <el-tag
              v-for="r in row.roles"
              :key="r.roleId"
              :type="getRoleTagType(r.roleCode)"
              effect="plain"
              class="role-badge"
              style="margin-right: 4px; margin-bottom: 4px;"
            >
              {{ r.roleName || getRoleText(r.roleCode) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)" effect="plain" class="status-badge">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="{ row }">
            <span>{{ formatDateTime(row.createTime) }}</span>
          </template>
        </el-table-column>
        <!-- <el-table-column prop="lastLoginTime" label="最后登录时间" width="180">
          <template #default="{ row }">
            <span>{{ row.lastLoginTime ? formatDateTime(row.lastLoginTime) : '从未登录' }}</span>
          </template>
        </el-table-column> -->

        <el-table-column fixed="right" class-name="user-actions-cell" width="200">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">
              编辑
            </el-button>
            <el-button type="success" size="small" @click="handleView(row)">
              查看
            </el-button>
            <el-button
              :type="row.status === 1 ? 'warning' : 'success'"
              size="small"
              @click="handleToggleStatus(row)"
            >
              {{ row.status === 1 ? "禁用" : "启用" }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 空状态 -->
      <div v-else-if="!loading" class="empty-state">
        <el-empty description="暂无用户数据" />
      </div>

      <!-- 分页 -->
      <div class="table-footer">
        <div class="total-info">
          共 <span class="total-count">{{ total }}</span> 条记录
        </div>
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>

    <!-- 添加/编辑用户弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
      destroy-on-close
    >
      <el-form
        :model="form"
        :rules="rules"
        ref="formRef"
        label-width="100px"
      >
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="头像" prop="avatar" v-if="form.id">
          <el-upload
            class="avatar-uploader"
            :show-file-list="false"
            :auto-upload="false"
            :on-change="handleAvatarChange"
          >
            <el-avatar v-if="form.avatar" :size="50" :src="getImageUrl(form.avatar)" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="form.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" type="email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-select v-model="form.gender" placeholder="请选择性别" style="width: 100%;">
            <el-option label="未知" :value="0" />
            <el-option label="男" :value="1" />
            <el-option label="女" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="生日" prop="birthday">
          <el-date-picker v-model="form.birthday" type="date" placeholder="选择生日" format="YYYY-MM-DD" value-format="YYYY-MM-DD" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="密码" prop="password" v-if="!form.id">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" />
        </el-form-item>
        <el-form-item label="角色" prop="roleIds">
          <el-select v-model="form.roleIds" multiple placeholder="请选择角色" style="width: 100%;">
            <el-option
              v-for="role in systemRoles"
              :key="role.roleId"
              :label="role.roleName"
              :value="role.roleId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 查看用户详情弹窗 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="用户详情"
      width="600px"
      destroy-on-close
    >
      <div class="user-detail" v-if="selectedUser">
        <div class="detail-item" style="width: 100%; text-align: center; margin-bottom: 20px;" v-if="selectedUser.avatar">
          <el-avatar :size="80" :src="getImageUrl(selectedUser.avatar)" />
        </div>
        <div class="detail-item">
          <span class="detail-label">用户ID：</span>
          <span class="detail-value">{{ selectedUser.id }}</span>
        </div>
        <div class="detail-item">
          <span class="detail-label">用户名：</span>
          <span class="detail-value">{{ selectedUser.username }}</span>
        </div>
        <div class="detail-item">
          <span class="detail-label">昵称：</span>
          <span class="detail-value">{{ selectedUser.nickname || '-' }}</span>
        </div>
        <div class="detail-item">
          <span class="detail-label">性别：</span>
          <span class="detail-value">{{ selectedUser.gender === 1 ? '男' : (selectedUser.gender === 2 ? '女' : '未知') }}</span>
        </div>
        <div class="detail-item">
          <span class="detail-label">生日：</span>
          <span class="detail-value">{{ selectedUser.birthday || '-' }}</span>
        </div>
        <div class="detail-item">
          <span class="detail-label">邮箱：</span>
          <span class="detail-value">{{ selectedUser.email }}</span>
        </div>
        <div class="detail-item">
          <span class="detail-label">手机号：</span>
          <span class="detail-value">{{ selectedUser.phone }}</span>
        </div>
        <div class="detail-item">
          <span class="detail-label">角色：</span>
          <span class="detail-value">
            <el-tag
              v-for="r in selectedUser.roles"
              :key="r.roleId"
              :type="getRoleTagType(r.roleCode)"
              effect="plain"
              style="margin-right: 4px;"
            >
              {{ r.roleName || getRoleText(r.roleCode) }}
            </el-tag>
          </span>
        </div>
        <div class="detail-item">
          <span class="detail-label">状态：</span>
          <span class="detail-value">{{ getStatusText(selectedUser.status) }}</span>
        </div>
        <div class="detail-item">
          <span class="detail-label">创建时间：</span>
          <span class="detail-value">{{ selectedUser.createTime }}</span>
        </div>
        <div class="detail-item">
          <span class="detail-label">最后登录时间：</span>
          <span class="detail-value">{{ selectedUser.lastLoginTime || '从未登录' }}</span>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { ElMessage } from 'element-plus';
import { Search, Refresh, Plus } from '@element-plus/icons-vue';
import AdminNavbar from '@/pages/admin/component/AdminNavbar.vue';
import AdminUserService from '@/admin/service/AdminUserService';
import { el } from 'element-plus/es/locales.mjs';

// 移除静态数据，定义响应式users列表
const users = ref<any[]>([]);
const systemRoles = ref<any[]>([]);

const total = ref(0);
const loading = ref(false);
const currentPage = ref(1);
const pageSize = ref(10);
const searchKeyword = ref('');
const statusFilter = ref('');
const roleFilter = ref('');

// 弹窗相关
const dialogVisible = ref(false);
const detailDialogVisible = ref(false);
const dialogTitle = ref('添加用户');
const form = reactive({
  id: '',
  username: '',  nickname: '',
  avatar: '',
  gender: 1,
  birthday: '',  email: '',
  phone: '',
  password: '',
  roleIds: [] as number[],
  status: 1
});
const selectedUser = ref<any>(null);
const formRef = ref<any>(null);
const avatarFile = ref<File | null>(null);

// 表单验证规则
const usernamePattern = /^[a-zA-Z0-9_]{4,20}$/;
const passwordPattern = /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d]{6,20}$/;
const nicknamePattern = /^[\u4e00-\u9fa5A-Za-z0-9_]{2,20}$/;
const phonePattern = /^1\d{10}$/;

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { pattern: usernamePattern, message: '用户名需为4-20位字母/数字/下划线', trigger: 'blur' }
  ],
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' },
    { pattern: nicknamePattern, message: '昵称需为2-20位中英文、数字或下划线', trigger: 'blur' }
  ],
  email: [{ required: true, message: '请输入邮箱', trigger: 'blur' }, { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: phonePattern, message: '请输入正确的11位手机号', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { pattern: passwordPattern, message: '密码需为6-20位且包含字母和数字', trigger: 'blur' }
  ],
  gender: [{ type: 'number', required: true, message: '请选择性别', trigger: 'change' }],
  roleIds: [{ type: 'array', required: true, message: '请至少选择一个角色', trigger: 'change' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
};

// 处理搜索
const handleSearch = () => {
  currentPage.value = 1;
  fetchUsers();
};

// 处理刷新
const handleRefresh = () => {
  fetchUsers();
};

// 处理添加用户
const handleAddUser = () => {
  dialogTitle.value = '添加用户';
  avatarFile.value = null;
  // 重置表单
  Object.assign(form, {
    id: '',
    username: '',
    nickname: '',
    avatar: '',
    gender: 1,
    birthday: '',
    email: '',
    phone: '',
    password: '',
    roleIds: [],
    status: 1
  });
  dialogVisible.value = true;
};

// 处理编辑用户
const handleEdit = async (row: any) => {
  try {
    const response = await AdminUserService.getUserById(row.id);
    const user = response?.body || response?.data?.body || response;
    
    if (user) {
      dialogTitle.value = '编辑用户';
      avatarFile.value = null;
      // 填充表单数据
      form.id = user.id;
      form.username = user.username;
      form.nickname = user.nickname || '';
      form.avatar = user.avatar || '';
      form.gender = user.gender !== undefined ? user.gender : 1;
      form.birthday = user.birthday || '';
      form.email = user.email || '';
      form.phone = user.phone || '';
      form.password = ''; // 编辑时通常不修改密码则为空
      
      // 处理角色数据
      if (user.roles && Array.isArray(user.roles)) {
        form.roleIds = user.roles.map((r: any) => r.roleId);
      } else {
        form.roleIds = [];
      }
      form.status = user.status;
      
      dialogVisible.value = true;
    }
  } catch (error: any) {
    ElMessage.error('获取用户信息失败: ' + (error.message || '未知错误'));
  }
};

// 处理查看用户详情
const handleView = async (row: any) => {
  try {
    const response = await AdminUserService.getUserById(row.id);
    const user = response?.body || response?.data?.body || response;
    if (user) {
      selectedUser.value = user;
      detailDialogVisible.value = true;
    }
  } catch (error: any) {
    ElMessage.error('获取用户信息失败: ' + (error.message || '未知错误'));
  }
};

// 处理切换用户状态
const handleToggleStatus = async (row: any) => {
  try {
    const newStatus = row.status === 1 ? 0 : 1;
    await AdminUserService.updateUserStatus(row.id, { status: newStatus });
    ElMessage.success('用户状态修改成功');
    row.status = newStatus;
  } catch (error: any) {
    ElMessage.error('修改状态失败: ' + (error.message || '未知错误'));
  }
};

// 处理表单提交
const handleSubmit = () => {
  formRef.value.validate(async (valid: boolean) => {
    if (valid) {
      if (form.id) {
        try {
          const formData = new FormData();
          formData.append('username', form.username || '');
          if (form.nickname) formData.append('nickname', form.nickname);
          if (form.email) formData.append('email', form.email);
          if (form.phone) formData.append('phone', form.phone);
          if (avatarFile.value) {
            formData.append('avatar', avatarFile.value);
          }

          // 更新基础属性
          await AdminUserService.updateUser(form.id, formData);
          
          // 更新用户角色
          if (form.roleIds && form.roleIds.length > 0) {
            await AdminUserService.updateUserRoles(form.id, { roleIds: form.roleIds });
          }

          // 更新状态（如果必要，这里可以判断是否更新状态）
          await AdminUserService.updateUserStatus(form.id, { status: form.status });

          ElMessage.success('用户更新成功');
          dialogVisible.value = false;
          fetchUsers();
        } catch (error: any) {
          ElMessage.error('更新失败: ' + (error.message || '未知错误'));
        }
      } else {
        try {
          const payload = {
            username: form.username.trim(),
            password: form.password,
            nickname: form.nickname.trim(),
            email: form.email?.trim() || '',
            phone: form.phone.trim(),
            gender: Number(form.gender),
            birthday: form.birthday || '',
            status: Number(form.status),
            roleIds: form.roleIds.map((id) => Number(id)),
          };

          await AdminUserService.createUser(payload);
          ElMessage.success('用户创建成功');
          dialogVisible.value = false;
          fetchUsers();
        } catch (error: any) {
          ElMessage.error('创建失败: ' + (error?.message || '未知错误'));
        }
      }
    }
  });
};

// 处理头像选择
const handleAvatarChange = (file: any) => {
  if (file && file.raw) {
    avatarFile.value = file.raw;
    // 使用创建的本地URL预览图片
    form.avatar = URL.createObjectURL(file.raw);
  }
};

// 处理分页大小变化
const handleSizeChange = (size: number) => {
  pageSize.value = size;
  fetchUsers();
};

// 处理分页当前页变化
const handleCurrentChange = (current: number) => {
  currentPage.value = current;
  fetchUsers();
};

// 获取角色标签类型
const getRoleTagType = (role: string) => {
  switch (role) {
    case 'SUPER_ADMIN':
    case 'ADMIN':
      return 'danger';
    case 'MERCHANT':
      return 'warning';
    case 'USER':
    default:
      return 'success';
  }
};

// 获取角色文本
const getRoleText = (role: string) => {
  switch (role) {
    case 'SUPER_ADMIN':
      return '超级管理员';
    case 'ADMIN':
      return '管理员';
    case 'MERCHANT':
      return '商家';
    case 'USER':
    default:
      return '普通用户';
  }
};

// 获取最高权限角色标识
const getPrimaryRole = (roles: any[]) => {
  if (!roles || roles.length === 0) return 'USER';
  const roleCodes = roles.map(r => r.roleCode);
  if (roleCodes.includes('SUPER_ADMIN')) return 'SUPER_ADMIN';
  if (roleCodes.includes('ADMIN')) return 'ADMIN';
  if (roleCodes.includes('MERCHANT')) return 'MERCHANT';
  return 'USER';
};

// 获取状态标签类型
const getStatusTagType = (status: number) => {
  return status === 1 ? 'success' : 'danger';
};

// 获取状态文本
const getStatusText = (status: number) => {
  return status === 1 ? '启用' : '禁用';
};

// 格式化时间，支持 ISO 时间字符串
const formatDateTime = (dateTime?: string) => {
  if (!dateTime) return '-';

  const date = new Date(dateTime);
  if (Number.isNaN(date.getTime())) return dateTime;

  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  const hours = String(date.getHours()).padStart(2, '0');
  const minutes = String(date.getMinutes()).padStart(2, '0');
  const seconds = String(date.getSeconds()).padStart(2, '0');

  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
};

// 加载用户列表
const fetchUsers = async () => {
  try {
    loading.value = true;
    const params: any = {
      page: currentPage.value,
      size: pageSize.value,
    };
    
    if (searchKeyword.value) params.keyword = searchKeyword.value;
    if (statusFilter.value !== '') params.status = statusFilter.value === 'active' ? 1 : 0;
    if (roleFilter.value) params.roleCode = roleFilter.value.toUpperCase();

    const response = await AdminUserService.getUsers(params);
    if (response) {
       // 处理返回的数据，因为可能是直接剥掉了body的结构
       const data = response.records ? response : response.body;
       if (data && data.records) {
         users.value = data.records.map((u: any) => ({
           ...u,
           role: getPrimaryRole(u.roles)
         }));
         total.value = data.total || 0;
       }
    }
  } catch (error) {
    console.error('加载用户列表失败:', error);
  } finally {
    loading.value = false;
  }
};

// 获取系统角色列表
const fetchSystemRoles = async () => {
  try {
    const res = await AdminUserService.getAllRoles();
    const data = res?.body || res?.data?.body || res;

    const roleList = Array.isArray(data)
      ? data
      : data?.records || data?.items || data?.list || data?.rows || [];

    systemRoles.value = Array.isArray(roleList)
      ? roleList
          .map((role: any) => ({
            roleId: Number(role?.roleId ?? role?.id),
            roleName: role?.roleName ?? role?.name ?? role?.code ?? '',
          }))
          .filter((role: any) => Number.isFinite(role.roleId) && !!role.roleName)
      : [];

    if (systemRoles.value.length === 0) {
      ElMessage.warning('未获取到角色列表，请检查角色接口返回结构');
    }
  } catch (error) {
    console.error('获取系统角色失败:', error);
    ElMessage.error('获取系统角色失败');
  }
};

// 获取完整的图片地址
const getImageUrl = (url: string) => {
  if (!url) return '';
  if (url.startsWith('http') || url.startsWith('blob:')) {
    return url;
  }
  const baseUrl = import.meta.env.VITE_IMG_BASE_URL || '';
  return `${baseUrl}${url.startsWith('/') ? url : '/' + url}`;
};

onMounted(() => {
  fetchUsers();
  fetchSystemRoles();
});
</script>

<style lang="scss">
@import "../styles/users.scss";
</style>