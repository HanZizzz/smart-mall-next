<template>
  <div class="verify-email-page">
    <section class="verify-email-section">
      <div class="verify-email-wrapper">
        <div class="verify-email-card">
          <h2 class="verify-email-title">Email Verification</h2>
          <p class="verify-email-subtitle">
            We have sent a verification email to
            <span class="email-highlight">{{ email }}</span
            >. Please enter the 6-digit verification code from the email.
          </p>

          <el-form
            ref="verifyFormRef"
            :model="verifyForm"
            :rules="verifyRules"
            class="verify-email-form"
            label-position="top"
          >
            <el-form-item label="Verification Code" prop="verificationCode">
              <div class="code-input-wrapper">
                <el-input
                  v-model="verifyForm.verificationCode"
                  placeholder="Please enter 6-digit verification code"
                  size="large"
                  prefix-icon="Key"
                  maxlength="6"
                  show-word-limit
                />
                <el-button
                  type="primary"
                  size="large"
                  class="code-btn"
                  @click="handleResendCode"
                  :disabled="countdown > 0"
                >
                  {{ countdown > 0 ? `Resend in ${countdown}s` : "Resend" }}
                </el-button>
              </div>
            </el-form-item>

            <el-form-item>
              <el-button
                type="primary"
                size="large"
                class="verify-btn"
                :loading="isLoading"
                @click="handleVerify"
              >
                Verify
              </el-button>
            </el-form-item>
          </el-form>

          <div class="help-section">
            <p class="help-text">
              Didn't receive the email? Check your spam folder or
              <a href="#" class="help-link" @click.prevent="handleResendCode">resend</a>
            </p>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, onUnmounted } from "vue";
import { useRouter, useRoute } from "vue-router";
import { ElMessage } from "element-plus";
import { Key } from "@element-plus/icons-vue";
import { doRegister, doPreRegister } from "@/service/LoginRegisterService";
import { useRegisterStore } from "@/stores/register";

const router = useRouter();
const route = useRoute();
const verifyFormRef = ref();
const isLoading = ref(false);
const countdown = ref(0);
const email = ref(route.query.email as string);
const registerStore = useRegisterStore();

// 动态控制body滚动，不影响其他页面
onMounted(() => {
  document.body.style.overflow = "hidden";
});

onUnmounted(() => {
  document.body.style.overflow = ""; // 离开页面时恢复滚动
});

const verifyForm = reactive({
  verificationCode: "",
});

const verifyRules = {
  verificationCode: [
    { required: true, message: "Please enter verification code", trigger: "blur" },
    {
      min: 6,
      max: 6,
      message: "Verification code must be 6 characters long",
      trigger: "blur",
    },
  ],
};

const handleResendCode = async () => {
  isLoading.value = true;

  try {
    // 重新发送验证码请求
    const response = await doPreRegister({
      username: registerStore.registerInfo.username,
      password: registerStore.registerInfo.password,
      email: registerStore.registerInfo.email,
      phone: registerStore.registerInfo.phoneNumber,
      nickname: registerStore.registerInfo.username,
      gender: 0,
      birthday: "",
      roleCodes: ["USER"],
    });

    if (response?.statusCodeValue === 200) {
      ElMessage.success("Verification code resent");
    }
    setTimeout(() => {
      isLoading.value = false;
      ElMessage.success("Verification code has been resent to your email");

      // 开始倒计时
      countdown.value = 60 * 10; // 10分钟倒计时
      const timer = setInterval(() => {
        countdown.value--;
        if (countdown.value <= 0) {
          clearInterval(timer);
        }
      }, 1000);
    }, 1000);
  } catch (error: any) {
    console.log("验证码发送失败", error);
    ElMessage.error(
      error.response?.data?.body?.message || error.response?.data?.message || error.message || "Failed to resend verification code, please try again later"
    );
  } finally {
    isLoading.value = false;
    registerStore.clearRegisterInfo();
  }
};

const handleVerify = async () => {
  if (!verifyFormRef.value) return;

  try {
    await verifyFormRef.value.validate();

    isLoading.value = true;

    const response = await doRegister({
      email: email.value,
      code: verifyForm.verificationCode,
    });

    if (response?.statusCodeValue === 200) {
      ElMessage.success("Verification successful!");
      registerStore.clearRegisterInfo();
      router.push("/login");
    } else {
      ElMessage.error(response.body || "Registration failed");
    }
  } catch (error: any) {
    isLoading.value = false;
    console.log("验证码验证失败", error);
    ElMessage.error(error.response?.data?.body?.message || error.response?.data?.message || error.message || "Registration failed, please try again later");
  }
};

// 页面加载后开始倒计时
onMounted(() => {
  countdown.value = 60 * 10; // 10分钟倒计时
  const timer = setInterval(() => {
    countdown.value--;
    if (countdown.value <= 0) {
      clearInterval(timer);
    }
  }, 1000);
});
</script>

<style lang="scss">
@use '@/styles/variables.scss' as *;

.verify-email-page {
  position: fixed; /* 固定定位，脱离文档流，彻底避免滚动 */
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  background-color: $color-background;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: $spacing-lg;
  font-family: $font-family-base;
  box-sizing: border-box;
  z-index: 999; /* 确保在最上层 */
}

.verify-email-section {
  width: 100%;
  max-width: 500px;
  box-sizing: border-box;
}

.verify-email-wrapper {
  display: flex;
  justify-content: center;
  width: 100%;
}

.verify-email-card {
  width: 100%;
  max-width: 500px;
  background: $color-white;
  padding: $spacing-2xl;
  border-radius: $border-radius-lg;
  box-shadow: $shadow-sm;
  transition: $transition-base;
  box-sizing: border-box;

  &:hover {
    box-shadow: $shadow-xl;
    transform: translateY(-4px);
  }
}

// 响应式设计
@media (max-width: 768px) {
  .verify-email-page {
    padding: $spacing-md;
  }

  .verify-email-card {
    padding: $spacing-lg;
  }
}

.verify-email-title {
  font-size: $font-size-3xl;
  font-weight: 300;
  color: $color-text;
  margin-bottom: $spacing-md;
  text-align: center;
  letter-spacing: -0.5px;
  line-height: 1.2;
}

.verify-email-subtitle {
  font-size: $font-size-base;
  color: $color-text-secondary;
  margin-bottom: $spacing-2xl;
  text-align: center;
  line-height: 1.6;
}

.verify-email-form {
  margin-bottom: $spacing-xl;
}

.code-input-wrapper {
  display: flex;
  gap: $spacing-md;
  align-items: center;

  .el-input {
    flex: 1;

    .el-input__wrapper {
      border-radius: $border-radius-sm;
      border: 1px solid $color-border;
      transition: $transition-base;

      &:hover {
        border-color: $color-primary;
      }

      &.is-focus {
        border-color: $color-primary;
        box-shadow: 0 0 0 2px rgba(238, 156, 167, 0.1);
      }
    }
  }

  .code-btn {
    width: 120px;
    background: transparent;
    border: 1px solid $color-primary;
    color: $color-primary;
    border-radius: $border-radius-sm;
    font-weight: 500;
    transition: $transition-base;

    &:hover:not(:disabled) {
      background: $color-primary;
      color: $color-white;
      transform: translateY(-2px);
      box-shadow: $shadow-lg;
    }

    &:active {
      transform: translateY(0);
    }
  }
}

.verify-btn {
  width: 100%;
  height: 48px;
  font-size: $font-size-lg;
  font-weight: 600;
  background: transparent;
  border: 2px solid #1a1a1a;
  color: #1a1a1a;
  border-radius: $border-radius-sm;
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

  &:hover:not(:disabled) {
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
}

.email-highlight {
  font-weight: 600;
  color: $color-primary;
}

.help-section {
  text-align: center;
  margin-top: $spacing-xl;
}

.help-text {
  font-size: $font-size-sm;
  color: $color-text-secondary;
  line-height: 1.6;
}

.help-link {
  color: $color-primary;
  font-weight: 500;
  text-decoration: none;
  transition: $transition-base;

  &:hover {
    color: darken($color-primary, 10%);
    text-decoration: underline;
  }
}
</style>
