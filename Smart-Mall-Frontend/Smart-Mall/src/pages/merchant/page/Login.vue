<template>
  <div class="merchant-login">
    <section class="merchant-login-section">
      <div class="merchant-login-wrapper">
        <div class="merchant-login-left">
          <div class="welcome-content">
            <h1 class="welcome-title">Welcome Back</h1>
            <p class="welcome-text">Login to your merchant account and manage your store</p>
          </div>
        </div>

        <div class="merchant-login-right">
          <div class="merchant-login-card">
            <!-- Logo -->
            <div class="login-logo">
              <el-icon :size="48" color="#2c3e50"><Shop /></el-icon>
              <h1 class="logo-title">Merchant Login</h1>
              <p class="logo-subtitle">Please login with your merchant account information</p>
            </div>

            <!-- 登录表单 -->
            <el-form
              ref="loginFormRef"
              :model="loginForm"
              :rules="loginRules"
              class="login-form"
              label-position="top"
              @submit.prevent="handleLogin"
            >
              <el-form-item label="Account" prop="account">
                <el-input
                  v-model="loginForm.account"
                  placeholder="Please enter your account (email)"
                  prefix-icon="User"
                  size="large"
                  @keyup.enter="handleLogin"
                />
              </el-form-item>

              <el-form-item label="Password" prop="password">
                <el-input
                  v-model="loginForm.password"
                  type="password"
                  placeholder="Please enter your password"
                  prefix-icon="Lock"
                  size="large"
                  show-password
                  @keyup.enter="handleLogin"
                />
              </el-form-item>

              <el-form-item prop="remember">
                <div class="login-options">
                  <el-checkbox v-model="rememberMe">Remember me</el-checkbox>
                  <el-button type="text" @click="handleForgotPassword">Forgot password?</el-button>
                </div>
              </el-form-item>

              <el-form-item>
                <el-button
                  type="primary"
                  size="large"
                  class="login-btn"
                  :loading="loginLoading"
                  @click="handleLogin"
                >
                  Login
                </el-button>
              </el-form-item>

              <div class="register-link">
                Don't have an account?
                <router-link to="/merchant/register" class="link">Sign up now</router-link>
              </div>
            </el-form>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Shop, User, Lock, View, Hide } from '@element-plus/icons-vue';
import { useRouter } from 'vue-router';
import { useMerchantInfoStore } from '@/stores/merchant';
import MerchantService from '@/service/MerchantService';

const router = useRouter();
const merchantStore = useMerchantInfoStore();

// 表单相关
const loginFormRef = ref();
const loginForm = reactive({
  account: '',
  password: ''
});

const loginRules = {
  account: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
};

const showPassword = ref(false);
const rememberMe = ref(true);
const loginLoading = ref(false);

// 处理登录
const handleLogin = async () => {
  if (!loginFormRef.value) return;

  try {
    await loginFormRef.value.validate();
    loginLoading.value = true;

    console.log('开始商家登录流程，账号:', loginForm.account);
    
    // 调用商家专用的登录API
    const loginResult = await MerchantService.doMerchantLogin(loginForm.account, loginForm.password);
    
    console.log('登录结果:', loginResult);
    
    // 检查登录结果
    if (loginResult && (loginResult.token || loginResult.body?.token)) {
      ElMessage.success('登录成功');
      
      // 检查商家是否已正确存储信息
      const merchantStore = useMerchantInfoStore();
      console.log('商家存储信息:', merchantStore.merchantInfo);
      
      // 跳转到商家后台首页
      router.push('/merchant/dashboard');
    } else {
      ElMessage.error('登录失败，请检查账号或密码');
      console.error('登录响应中没有token:', loginResult);
    }
    
    loginLoading.value = false;
  } catch (error: any) {
    loginLoading.value = false;
    
    console.error('商家登录完整错误详情:', error);
    
    // 更详细的错误信息显示
    if (error.response) {
      console.log('错误响应状态:', error.response.status);
      console.log('错误响应数据:', error.response.data);
      console.log('错误响应头:', error.response.headers);
      
      if (error.response.status === 401) {
        ElMessage.error('账号或密码错误');
      } else if (error.response.status === 403) {
        ElMessage.error('账号权限不足，请联系管理员');
      } else if (error.response.data) {
        const errorMessage = error.response.data.message || error.response.data.error || `登录失败 (${error.response.status})`;
        ElMessage.error(errorMessage);
      } else {
        ElMessage.error(`登录失败 (${error.response.status})`);
      }
    } else if (error.message) {
      ElMessage.error(error.message);
    } else {
      ElMessage.error('登录失败，请检查网络连接或联系管理员');
    }
  }
};

// 处理忘记密码
const handleForgotPassword = () => {
  ElMessage.info('忘记密码功能正在开发中...');
};

// 处理注册
const handleRegister = () => {
  router.push('/merchant/register');
};
</script>

<style lang="scss">
@import '../styles/login.scss';
</style>