<template>
  <div class="admin-login-page">
    <section class="admin-login-section">
      <div class="admin-login-wrapper">
        <div class="admin-login-left">
          <div class="welcome-content">
            <h1 class="welcome-title">Welcome Back</h1>
            <p class="welcome-text">Login to your admin account and manage the mall</p>
          </div>
        </div>

        <div class="admin-login-right">
          <div class="admin-login-card">
            <h2 class="login-title">Admin Login</h2>
            <p class="login-subtitle">Please login with your admin account information</p>

            <el-form
              ref="loginFormRef"
              :model="loginForm"
              :rules="loginRules"
              class="login-form"
              label-position="top"
            >
              <el-form-item label="Account" prop="account">
                <el-input
                  v-model="loginForm.account"
                  placeholder="Please enter your admin account"
                  size="large"
                  prefix-icon="Message"
                />
              </el-form-item>

              <el-form-item label="Password" prop="password">
                <el-input
                  v-model="loginForm.password"
                  type="password"
                  placeholder="Please enter your admin password"
                  size="large"
                  prefix-icon="Lock"
                  show-password
                />
              </el-form-item>

              <el-form-item prop="remember">
                <el-checkbox v-model="loginForm.remember"> Remember me </el-checkbox>
              </el-form-item>

              <el-form-item>
                <el-button
                  type="primary"
                  size="large"
                  class="login-btn"
                  :loading="isLoading"
                  @click="handleLogin"
                >
                  Login
                </el-button>
              </el-form-item>
            </el-form>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, watch, onMounted, onUnmounted } from "vue";
import { useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import { Message, Lock } from "@element-plus/icons-vue";
import { useLoginStore } from "@/stores/login.ts";
import { useAdminUserInfoStore } from "@/admin/stores/adminUser";
import request from "@/admin/utils/request";
import AdminUserService from "@/admin/service/AdminUserService";

const router = useRouter();
const loginFormRef = ref();
const isLoading = ref(false);
const loginStore = useLoginStore();
const adminUserStore = useAdminUserInfoStore();

// 动态控制body滚动，不影响其他页面
onMounted(() => {
  document.body.style.overflow = "hidden";
  console.log("Admin login page mounted");
});

onUnmounted(() => {
  document.body.style.overflow = ""; // 离开页面时恢复滚动
  console.log("Admin login page unmounted");
});

const loginForm = reactive({
  account: loginStore.account,
  password: loginStore.password,
  remember: loginStore.remember,
});

const loginRules = {
  account: [
    { required: true, message: "请输入管理员账号", trigger: "blur" },
    { type: "string", message: "请输入正确的邮箱格式", trigger: "blur" },
  ],
  password: [
    { required: true, message: "请输入管理员密码", trigger: "blur" },
    { min: 6, message: "密码长度不能少于6位", trigger: "blur" },
  ],
  remember: [],
};

const handleLogin = async () => {
  if (!loginFormRef.value) return;

  try {
    await loginFormRef.value.validate();

    isLoading.value = true;

    // 调用管理员登录接口
    const response = await request.post("/auth/login", {
      account: loginForm.account,
      password: loginForm.password,
    });

    isLoading.value = false;

    if (response) {
      const res = response as any;
      ElMessage.success("登录成功");
      // console.log(response);
      console.log("token:", res.token);

      // 存储token
      const token = res.token as string;
      if (token) {
        AdminUserService.storeToken(token);
        // 更新Pinia store中的token
        adminUserStore.adminRequestInfo.token = token;
      }

      // 保存登录信息到Pinia
      if (loginForm.remember) {
        loginStore.setLoginInfo(loginForm.account, loginForm.password, true);
      } else {
        loginStore.clearLoginInfo();
      }

      // 获取并存储管理员用户信息
      try {
        await AdminUserService.getCurrentAdminUserInfoAndStore();
        console.log("管理员用户信息已成功存储");
      } catch (error) {
        console.error("获取管理员用户信息失败:", error);
        // 不阻止登录流程，继续跳转到首页
      }

      // 跳转到管理员首页
      router.push("/admin/dashboard");
    } else {
      ElMessage.error("登录失败，请检查账号或密码");
    }
  } catch (error: any) {
    isLoading.value = false;

    // 检查是否是登录成功但其他操作失败
    if (error.response && error.response.status === 200) {
      ElMessage.success("登录成功");

      // 尝试从错误响应中获取token
      const token = error.response?.token || error.response?.body?.token;
      if (token) {
        AdminUserService.storeToken(token);
      }

      // 跳转到管理员首页
      router.push("/admin/dashboard");
    } else {
      ElMessage.error("登录失败，请检查账号或密码");
      console.error("登录失败:", error);
    }
  }
};

// 监听remember状态变化
watch(
  () => loginForm.remember,
  (newVal) => {
    if (newVal) {
      loginStore.setLoginInfo(loginForm.account, loginForm.password, true);
    } else {
      loginStore.clearLoginInfo();
    }
  }
);
</script>
<style scoped lang="scss">
@use "@/pages/admin/styles/Login.scss" as *;
</style>
