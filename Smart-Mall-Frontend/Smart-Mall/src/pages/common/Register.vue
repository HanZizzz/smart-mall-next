<template>
  <div class="register-page">
    <section class="register-section">
      <div class="register-wrapper">
        <div class="register-left">
          <div class="welcome-content">
            <h1 class="welcome-title">Create New Account</h1>
            <p class="welcome-text">Join us and start your shopping journey</p>
            <div class="benefits-list">
              <div class="benefit-item">
                <el-icon class="benefit-icon"><Check /></el-icon>
                <span>Fast and convenient checkout</span>
              </div>
              <div class="benefit-item">
                <el-icon class="benefit-icon"><Check /></el-icon>
                <span>Save multiple shipping addresses</span>
              </div>
              <div class="benefit-item">
                <el-icon class="benefit-icon"><Check /></el-icon>
                <span>View order history</span>
              </div>
              <div class="benefit-item">
                <el-icon class="benefit-icon"><Check /></el-icon>
                <span>Exclusive member benefits</span>
              </div>
            </div>
          </div>
        </div>

        <div class="register-right">
          <div class="register-card">
            <h2 class="register-title">Register</h2>
            <p class="register-subtitle">Please fill in your information</p>

            <el-form
              ref="registerFormRef"
              :model="registerForm"
              :rules="registerRules"
              class="register-form"
              label-position="top"
            >
              <el-form-item label="Username" prop="username">
                <el-input
                  v-model="registerForm.username"
                  placeholder="Please enter username"
                  size="default"
                  prefix-icon="User"
                />
              </el-form-item>

              <el-form-item label="Email" prop="email">
                <el-input
                  v-model="registerForm.email"
                  type="email"
                  placeholder="Please enter email address"
                  size="default"
                  prefix-icon="Message"
                />
              </el-form-item>

              <el-form-item label="Phone Number" prop="phone">
                <el-input
                  v-model="registerForm.phone"
                  placeholder="Please enter phone number"
                  size="default"
                  prefix-icon="Phone"
                />
              </el-form-item>

              <el-form-item label="Password" prop="password">
                <el-input
                  v-model="registerForm.password"
                  type="password"
                  placeholder="At least 6 characters"
                  size="default"
                  prefix-icon="Lock"
                  show-password
                />
              </el-form-item>

              <el-form-item label="Confirm Password" prop="confirmPassword">
                <el-input
                  v-model="registerForm.confirmPassword"
                  type="password"
                  placeholder="Please re-enter password"
                  size="default"
                  prefix-icon="Lock"
                  show-password
                />
              </el-form-item>

              <el-form-item prop="agree">
                <el-checkbox v-model="registerForm.agree" size="small">
                  I agree to the <a href="#" class="link">User Agreement</a> &
                  <a href="#" class="link">Privacy Policy</a>
                </el-checkbox>
              </el-form-item>

              <el-form-item>
                <el-button
                  type="primary"
                  size="default"
                  class="register-btn"
                  :loading="isLoading"
                  @click="handleRegister"
                >
                  Register Now
                </el-button>
              </el-form-item>

              <div class="login-link">
                <span>Already have an account?</span>
                <router-link to="/login" class="link">Login Now</router-link>
              </div>
            </el-form>

            <!-- <div class="divider">
              <span>Or register with</span>
            </div>

            <div class="social-login">
              <el-button class="social-btn wechat" size="default">
                <el-icon><ChatDotRound /></el-icon>
                WeChat
              </el-button>
              <el-button class="social-btn phone" size="default">
                <el-icon><Phone /></el-icon>
                Phone
              </el-button>
            </div> -->
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, onUnmounted } from "vue";
import { useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import { Check, User, Message, Phone, Lock, ChatDotRound } from "@element-plus/icons-vue";
import { doPreRegister } from "@/service/LoginRegisterService";
import { useRegisterStore } from "@/stores/register";

const router = useRouter();
const registerFormRef = ref();
const isLoading = ref(false);
const registerStore = useRegisterStore();

// 严格对齐登录/验证页的动态滚动控制
onMounted(() => {
  document.body.style.overflow = "hidden";
});

onUnmounted(() => {
  document.body.style.overflow = "";
});

const registerForm = reactive({
  username: "",
  email: "",
  phone: "",
  password: "",
  confirmPassword: "",
  agree: false,
});

const validateConfirmPassword = (rule: any, value: any, callback: any) => {
  if (value === "") {
    callback(new Error("Please re-enter password"));
  } else if (value !== registerForm.password) {
    callback(new Error("Passwords do not match"));
  } else {
    callback();
  }
};

const registerRules = {
  username: [
    { required: true, message: "Please enter username", trigger: "blur" },
    { min: 6, max: 20, message: "6-20 characters", trigger: "blur" },
  ],
  email: [
    { required: true, message: "Please enter email", trigger: "blur" },
    { type: "email", message: "Invalid email format", trigger: "blur" },
  ],
  phone: [
    { required: true, message: "Please enter phone", trigger: "blur" },
    { pattern: /^1[3-9]\d{9}$/, message: "Invalid phone number", trigger: "blur" },
  ],
  password: [
    { required: true, message: "Please enter password", trigger: "blur" },
    { min: 8, max: 16, message: "8-16 characters", trigger: "blur" },
  ],
  confirmPassword: [
    { required: true, validator: validateConfirmPassword, trigger: "blur" },
  ],
  agree: [
    {
      validator: (rule: any, value: any, callback: any) => {
        if (!value) callback(new Error("Please agree to terms"));
        else callback();
      },
      trigger: "change",
    },
  ],
};

const handleRegister = async () => {
  if (!registerFormRef.value) return;

  try {
    await registerFormRef.value.validate();
    isLoading.value = true;
    console.log("====== Registration form validated", { ...registerForm });

    // 预注册请求
    const response = await doPreRegister({
      username: registerForm.username,
      password: registerForm.password,
      email: registerForm.email,
      phone: registerForm.phone,
      nickname: registerForm.username,
      gender: 0,
      birthday: "",
      roleCodes: ["USER"],
    });

    isLoading.value = false;
    console.log("====== Pre-registration response", response);

    if (response?.statusCodeValue === 200) {
      ElMessage.success("Verification code sent");
      registerStore.setRegisterInfo({
        username: registerForm.username,
        email: registerForm.email,
        phoneNumber: registerForm.phone,
        password: registerForm.password,
      });

      router.push({ path: "/verify-email", query: { email: registerForm.email } });
    } else {
      ElMessage.error(response.body || "Registration failed");
    }
  } catch (error: any) {
    isLoading.value = false;
    console.log("Registration failed", error);
    ElMessage.error(error.response?.data?.body?.message || error.response?.data?.message || error.message || "Registration failed, please try again later");
  }
};
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

/* 100%对齐登录/验证页的根布局 */
.register-page {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: $color-background;
  padding: 16px;
  box-sizing: border-box;
  font-family: $font-family-base;
  color: $color-text;
  line-height: 1.6;
  z-index: 999;
  overflow: hidden;
}

.register-section {
  width: 100%;
  max-width: 1200px;
  box-sizing: border-box;
}

.register-wrapper {
  display: flex;
  gap: 60px;
  align-items: center;
  justify-content: center;
  width: 100%;

  @media (max-width: 768px) {
    flex-direction: column;
    gap: 0;
  }
}

/* 左侧：严格对齐登录页的欢迎区 */
.register-left {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;

  .welcome-content {
    max-width: 480px;

    .welcome-title {
      font-size: 48px;
      font-weight: 700;
      margin: 0 0 12px 0;
      background: linear-gradient(135deg, $color-primary 0%, $color-secondary 100%);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
      background-clip: text;
      line-height: 1.2;
    }

    .welcome-text {
      font-size: 18px;
      color: $color-text-secondary;
      margin: 0 0 32px 0;
    }

    .benefits-list {
      display: flex;
      flex-direction: column;
      gap: 16px;

      .benefit-item {
        display: flex;
        align-items: center;
        gap: 10px;
        font-size: 16px;
        color: $color-text;

        .benefit-icon {
          width: 22px;
          height: 22px;
          color: $color-primary;
        }
      }
    }
  }

  @media (max-width: 768px) {
    display: none;
  }
}

/* 右侧：严格对齐验证页的表单容器 */
.register-right {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  max-width: 420px;
  width: 100%;

  @media (max-width: 768px) {
    max-width: 100%;
  }
}

.register-card {
  width: 100%;
  background: $color-white;
  padding: 36px 32px;
  border-radius: $border-radius-lg;
  box-shadow: $shadow-sm;
  transition: $transition-base;
  box-sizing: border-box;

  &:hover {
    box-shadow: $shadow-xl;
    transform: translateY(-2px);
  }

  @media (max-width: 576px) {
    padding: 24px 16px;
    border-radius: 12px;
  }

  .register-title {
    font-size: $font-size-2xl;
    font-weight: 600;
    margin: 0 0 6px 0;
    color: $color-text;
    text-align: center;
    line-height: 1.2;

    @media (max-width: 576px) {
      font-size: $font-size-xl;
    }
  }

  .register-subtitle {
    font-size: $font-size-sm;
    color: $color-text-secondary;
    margin: 0 0 24px 0;
    text-align: center;
    line-height: 1.5;

    @media (max-width: 576px) {
      font-size: 13px;
      margin: 0 0 20px 0;
    }
  }

  .register-form {
    :deep(.el-form-item) {
      margin-bottom: 18px;

      @media (max-width: 576px) {
        margin-bottom: 16px;
      }

      .el-form-item__label {
        font-weight: 500;
        color: $color-text;
        font-size: 14px;
        margin-bottom: 6px;
        padding: 0;
        line-height: 1.4;

        @media (max-width: 576px) {
          font-size: 13px;
        }
      }

      .el-input__wrapper {
        border-radius: $border-radius-sm;
        border: 1px solid $color-border;
        background: $color-white;
        transition: $transition-base;
        box-shadow: none;
        padding: 0 12px;

        &:hover {
          border-color: $color-primary;
        }

        &.is-focus {
          border-color: $color-primary;
          box-shadow: 0 0 0 2px rgba($color-primary, 0.1);
        }

        @media (max-width: 576px) {
          padding: 0 10px;
        }
      }

      .el-checkbox {
        .el-checkbox__label {
          color: $color-text-secondary;
          font-size: 13px;
          padding-left: 6px;
          line-height: 1.4;

          @media (max-width: 576px) {
            font-size: 12px;
          }
        }

        .el-checkbox__input.is-checked .el-checkbox__inner {
          background-color: $color-primary;
          border-color: $color-primary;
        }
      }
    }

    /*  电脑端注册按钮高度强制生效  */
    :deep(.register-btn) {
      width: 100% !important;
      height: 48px !important; /* 电脑端高度强制48px */
      min-height: 48px !important; /* 强制最小高度，覆盖Element Plus默认 */
      border-radius: $border-radius-sm !important;
      font-weight: 600 !important;
      font-size: 14px !important;
      letter-spacing: 0.5px !important;
      background: transparent !important;
      border: 2px solid #1a1a1a !important;
      color: #1a1a1a !important;
      transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1) !important;
      position: relative !important;
      overflow: hidden !important;
      display: inline-flex !important;
      align-items: center !important;
      justify-content: center !important;
      line-height: normal !important;
      padding: 0 16px !important;

      /* 小屏：高度40px */
      @media (max-width: 576px) {
        height: 40px !important;
        min-height: 40px !important;
        font-size: 13px !important;
      }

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

      &:hover:not(:disabled) {
        background: #1a1a1a !important;
        color: white !important;
        transform: translateY(-1px) !important;
        box-shadow: 0 6px 16px rgba(0, 0, 0, 0.2) !important;
        border-color: #1a1a1a !important;

        &::before {
          left: 100%;
        }
      }

      &:active {
        transform: translateY(0) !important;
      }
    }

    .login-link {
      text-align: center;
      margin-top: 8px;
      font-size: 13px;
      color: $color-text-secondary;

      @media (max-width: 576px) {
        font-size: 12px;
        margin-top: 6px;
      }

      .link {
        color: $color-primary;
        font-weight: 500;
        text-decoration: none;
        transition: $transition-base;

        &:hover {
          text-decoration: underline;
        }
      }
    }
  }

  .link {
    color: $color-primary;
    text-decoration: none;
    transition: $transition-base;

    &:hover {
      text-decoration: underline;
    }
  }

  .divider {
    position: relative;
    text-align: center;
    margin: 24px 0 18px 0;

    @media (max-width: 576px) {
      margin: 20px 0 16px 0;
    }

    &::before {
      content: "";
      position: absolute;
      top: 50%;
      left: 0;
      right: 0;
      height: 1px;
      background: $color-border;
    }

    span {
      position: relative;
      background: $color-white;
      padding: 0 16px;
      color: $color-text-muted;
      font-size: 13px;

      @media (max-width: 576px) {
        font-size: 12px;
        padding: 0 12px;
      }
    }
  }

  /*  社交登录按钮样式保持不变 */
  .social-login {
    display: flex;
    gap: 12px;
    width: 100% !important;
    box-sizing: border-box !important;
    padding: 0 !important;
    margin: 0 !important;

    /* 小屏：垂直排列绝对居中 */
    @media (max-width: 576px) {
      flex-direction: column;
      gap: 12px;
      align-items: center;
      justify-content: center;

      :deep(.el-button.social-btn) {
        width: 100% !important;
        max-width: 100% !important;
        min-width: 100% !important;
        box-sizing: border-box !important;
        margin: 0 !important;
        float: none !important;

        height: 40px !important;
        min-height: 40px !important;
        max-height: 40px !important;

        display: inline-flex !important;
        flex-direction: row !important;
        align-items: center !important;
        justify-content: center !important;
        vertical-align: middle !important;
        text-align: center !important;

        line-height: normal !important;
        padding: 0 16px !important;
        font-size: 13px !important;
        border-radius: $border-radius-sm !important;
        border: 1px solid $color-border !important;
        background: $color-white !important;
        color: $color-text !important;
        transition: $transition-base !important;

        .el-icon {
          font-size: 18px !important;
          width: 18px !important;
          height: 18px !important;
          min-width: 18px !important;
          max-width: 18px !important;
          flex-shrink: 0 !important;
          line-height: 1 !important;
          text-align: center !important;
          margin: 0 !important;
          padding: 0 !important;
        }

        span {
          flex-shrink: 0 !important;
          line-height: normal !important;
          margin: 0 0 0 8px !important;
          padding: 0 !important;
        }

        &.wechat:hover:not(:disabled) {
          background: #07c160 !important;
          color: white !important;
          border-color: #07c160 !important;
        }

        &.phone:hover:not(:disabled) {
          border-color: $color-primary !important;
          color: $color-primary !important;
        }
      }
    }

    /* 大屏：水平排列平分宽度 */
    @media (min-width: 577px) {
      :deep(.el-button.social-btn) {
        flex: 1;
        width: 0;
        min-width: 0;
        max-width: 100%;
      }
    }
  }
}
</style>
