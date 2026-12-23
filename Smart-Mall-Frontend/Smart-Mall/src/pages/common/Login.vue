<template>
  <div class="login-page">
    <section class="login-section">
      <div class="login-wrapper">
        <div class="login-left">
          <div class="welcome-content">
            <h1 class="welcome-title">Welcome Back</h1>
            <p class="welcome-text">Login to your account and continue shopping</p>
          </div>
        </div>

        <div class="login-right">
          <div class="login-card">
            <h2 class="login-title">Login</h2>
            <p class="login-subtitle">Please login with your account information</p>

            <el-form
              ref="loginFormRef"
              :model="loginForm"
              :rules="loginRules"
              class="login-form"
              label-position="top"
            >
              <el-form-item label="Email" prop="account">
                <el-input
                  v-model="loginForm.account"
                  placeholder="Please enter your email"
                  size="large"
                  prefix-icon="Message"
                />
              </el-form-item>

              <el-form-item label="Password" prop="password">
                <el-input
                  v-model="loginForm.password"
                  type="password"
                  placeholder="Please enter your password"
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

            <div class="register-link">
              <span>Don't have an account?</span>
              <router-link to="/register" class="link">Sign up now</router-link>
            </div>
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
import { doLogin } from "@/service/LoginRegisterService";
import { useUserInfoStore } from "@/stores/user";
import { getCartCount, getStarCount } from "@/api/user";

const router = useRouter();
const loginFormRef = ref();
const isLoading = ref(false);
const loginStore = useLoginStore();
const userStore = useUserInfoStore();

// 动态控制body滚动，不影响其他页面
onMounted(() => {
  document.body.style.overflow = "hidden";
  console.log("Login page mounted");
});

onUnmounted(() => {
  document.body.style.overflow = ""; // 离开页面时恢复滚动
  console.log("Login page unmounted");
});

const loginForm = reactive({
  account: loginStore.account,
  password: loginStore.password,
  remember: loginStore.remember,
});

const loginRules = {
  account: [
    { required: true, message: "Please enter account", trigger: "blur" },
    { type: "string", message: "Please enter valid account format", trigger: "blur" },
  ],
  password: [
    { required: true, message: "Please enter password", trigger: "blur" },
    { min: 6, message: "Password must be at least 6 characters long", trigger: "blur" },
  ],
};

const handleLogin = async () => {
  if (!loginFormRef.value) return;

  try {
    await loginFormRef.value.validate();

    isLoading.value = true;

    // 登录逻辑
    const response = await doLogin(loginForm.account, loginForm.password);

    isLoading.value = false;

    if (response && (response.token || response.body?.token)) {
      ElMessage.success("登录成功");
      if (loginForm.remember) {
        loginStore.setLoginInfo(loginForm.account, loginForm.password, true);
      } else {
        loginStore.clearLoginInfo();
      }

      // 登录成功后更新用户信息并获取购物车和收藏数量
      // doLogin内部已经调用了UserService.getCurrentUserInfoAndStore()

      // 添加调试信息，检查用户信息是否已存储
      setTimeout(() => {
        const userStore = useUserInfoStore();
        console.log("登录后用户信息:", userStore.userInfo);
        console.log("用户ID:", userStore.userInfo.id);
        console.log(
          "用户是否登录:",
          userStore.userInfo.id && userStore.userInfo.id !== ""
        );
      }, 100);

      // 获取购物车和收藏数量
      getCartCount()
        .then((count: number) => {
          console.log("购物车数量:", count);
        })
        .catch((error: any) => {
          console.error("获取购物车数量失败", error);
        });
      getStarCount()
        .then((count: number) => {
          console.log("收藏数量:", count);
        })
        .catch((error: any) => {
          console.error("获取收藏数量失败", error);
        });

      // 登录成功后跳转到首页
      router.push("/home");
    } else {
      ElMessage.error("登录失败，请检查账号或密码");
    }
  } catch (error) {
    isLoading.value = false;
    ElMessage.error("登录失败，请检查账号或密码");
    console.error("登录失败:", error);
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
.login-page {
  position: fixed; /* 固定定位，脱离文档流，避免滚动 */
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  background-color: #f8f8f8;
  font-family: "Inter", -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  box-sizing: border-box;
  z-index: 999; /* 确保在最上层 */
}

.login-section {
  width: 100%;
  max-width: 1200px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.login-wrapper {
  width: 100%;
  display: flex;
  gap: 60px;
  align-items: center;
  justify-content: center;

  @media (max-width: 768px) {
    flex-direction: column;
    gap: 40px;
  }
}

.login-left {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;

  .welcome-content {
    .welcome-title {
      font-size: 48px;
      font-weight: 700;
      margin: 0 0 16px 0;
      background: linear-gradient(135deg, #ee9ca7 0%, #ffdde1 100%);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
      background-clip: text;

      @media (max-width: 576px) {
        font-size: 36px;
      }
    }

    .welcome-text {
      font-size: 18px;
      color: #666;
      margin: 0;

      @media (max-width: 576px) {
        font-size: 16px;
      }
    }
  }

  @media (max-width: 576px) {
    display: none;
  }
}

.login-right {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  max-width: 400px;

  @media (max-width: 576px) {
    width: 100%;
    max-width: 380px;
  }
}

.login-card {
  width: 100%;
  background: white;
  border-radius: 16px;
  padding: 48px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.05);
  box-sizing: border-box;

  @media (max-width: 576px) {
    padding: 32px 24px;
  }

  .login-title {
    font-size: 28px;
    font-weight: 600;
    margin: 0 0 8px 0;
    color: #1a1a1a;
    text-align: center;

    @media (max-width: 576px) {
      font-size: 24px;
    }
  }

  .login-subtitle {
    font-size: 14px;
    color: #666;
    margin: 0 0 24px 0;
    text-align: center;

    @media (max-width: 576px) {
      font-size: 13px;
    }
  }

  .register-link {
    text-align: center;
    font-size: 14px;
    color: #666;
    margin-top: 8px;

    .link {
      color: #ee9ca7;
      text-decoration: none;
      font-weight: 500;

      &:hover {
        text-decoration: underline;
      }
    }
  }

  .login-form {
    :deep(.el-form-item) {
      margin-bottom: 24px;

      .el-form-item__label {
        font-weight: 500;
        color: #1a1a1a;
        font-size: 14px;
      }

      .el-input__wrapper {
        border-radius: 8px;
        transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
        box-shadow: 0 0 0 1px #e0e0e0 inset;

        &:hover {
          box-shadow: 0 0 0 1px #ee9ca7 inset;
        }

        &.is-focus {
          box-shadow: 0 0 0 1px #ee9ca7 inset !important;
        }
      }

      .el-checkbox__label {
        color: #666;
        font-size: 14px;
      }

      .el-checkbox__input.is-checked .el-checkbox__inner {
        background-color: #ee9ca7;
        border-color: #ee9ca7;
      }
    }

    .login-btn {
      width: 100%;
      height: 48px;
      border-radius: 8px;
      font-weight: 600;
      font-size: 14px;
      letter-spacing: 1px;
      background: transparent;
      border: 2px solid #1a1a1a;
      color: #1a1a1a;
      transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
      position: relative;
      overflow: hidden;

      &::before {
        content: "";
        position: absolute;
        top: 0;
        left: -100%;
        width: 100%;
        height: 100%;
        background: linear-gradient(
          90deg,
          transparent,
          rgba(255, 255, 255, 0.2),
          transparent
        );
        transition: left 0.6s ease;
      }

      &:hover {
        background: #1a1a1a;
        color: white;
        transform: translateY(-2px);
        box-shadow: 0 8px 20px rgba(0, 0, 0, 0.3);
        border-color: #1a1a1a;

        &::before {
          left: 100%;
        }
      }

      &:active {
        transform: translateY(0);
      }

      @media (max-width: 576px) {
        height: 40px;
        font-size: 13px;
        letter-spacing: 0.5px;
      }
    }
  }
}
</style>
