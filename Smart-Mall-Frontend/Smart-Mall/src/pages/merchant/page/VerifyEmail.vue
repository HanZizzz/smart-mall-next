<template>
  <div class="merchant-verify-email-page">
    <div class="verify-section">
      <div class="verify-container">
        <div class="verify-content">
          <!-- Logo -->
          <div class="logo-section">
            <h1 class="logo">Mall Merchant</h1>
            <p class="subtitle">Merchant Account Verification</p>
          </div>

          <!-- 验证表单 -->
          <div class="form-section">
            <el-card class="verify-card" shadow="hover">
              <template #header>
                <div class="card-header">
                  <span>Verify Your Email</span>
                </div>
              </template>

              <el-alert
                :title="`We've sent a 6-digit verification code to ${email || 'your email'}`"
                type="info"
                :closable="false"
                show-icon
                class="info-alert"
              />

              <el-form
                ref="verifyFormRef"
                :model="verifyForm"
                :rules="verifyRules"
                label-position="top"
                class="verify-form"
              >
                <el-form-item label="Verification Code" prop="code">
                  <div class="code-input-section">
                    <el-input
                      v-model="verifyForm.code"
                      placeholder="Enter 6-digit code"
                      maxlength="6"
                      show-word-limit
                      size="large"
                      class="code-input"
                    />
                    <el-button
                      type="primary"
                      :disabled="countdown > 0"
                      @click="handleResendCode"
                      class="resend-button"
                    >
                      {{ countdown > 0 ? `${countdown}s` : 'Resend Code' }}
                    </el-button>
                  </div>
                </el-form-item>

                <el-form-item>
                  <el-button
                    type="primary"
                    size="large"
                    :loading="isLoading"
                    @click="handleVerify"
                    class="verify-button"
                  >
                    Verify & Complete Registration
                  </el-button>
                </el-form-item>
              </el-form>

              <div class="timer-section">
                <el-alert
                  v-if="countdown > 0"
                  :title="`Code expires in ${formatTime(countdown)}`"
                  type="warning"
                  :closable="false"
                  show-icon
                />
              </div>

              <div class="back-section">
                <router-link to="/merchant/register" class="back-link">
                  <el-button type="text">
                    <el-icon><ArrowLeft /></el-icon>
                    Back to Registration
                  </el-button>
                </router-link>
              </div>
            </el-card>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, onUnmounted } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { ElMessage, type FormInstance, type FormRules } from 'element-plus';
import { ArrowLeft } from '@element-plus/icons-vue';
import { useRegisterStore } from '@/stores/register';
import { doRegister, doPreRegister } from '@/service/LoginRegisterService';

const router = useRouter();
const route = useRoute();
const registerStore = useRegisterStore();
const email = ref(route.query.email as string);

// 表单引用
const verifyFormRef = ref<FormInstance>();

// 加载状态
const isLoading = ref(false);

// 倒计时（10分钟 = 600秒）
const countdown = ref(600);
let countdownTimer: number | null = null;

// 验证表单数据
const verifyForm = reactive({
  code: '',
});

// 表单验证规则
const verifyRules: FormRules = {
  code: [
    { required: true, message: 'Please enter verification code', trigger: 'blur' },
    { len: 6, message: 'Verification code must be 6 digits', trigger: 'blur' },
  ],
};

// 格式化时间显示
const formatTime = (seconds: number) => {
  const mins = Math.floor(seconds / 60);
  const secs = seconds % 60;
  return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`;
};

// 开始倒计时
const startCountdown = () => {
  if (countdownTimer) clearInterval(countdownTimer);
  countdown.value = 600;
  
  countdownTimer = window.setInterval(() => {
    if (countdown.value > 0) {
      countdown.value--;
    } else {
      if (countdownTimer) {
        clearInterval(countdownTimer);
        countdownTimer = null;
      }
    }
  }, 1000);
};

// 重发验证码
const handleResendCode = async () => {
  try {
    isLoading.value = true;

    const response = await doPreRegister({
      username: registerStore.registerInfo.username,
      password: registerStore.registerInfo.password,
      email: registerStore.registerInfo.email,
      phone: registerStore.registerInfo.phoneNumber,
      nickname: registerStore.registerInfo.username,
      gender: 0,
      birthday: '',
      roleCodes: ['MERCHANT'],
    });

    isLoading.value = false;

    if (response?.statusCodeValue === 200) {
      ElMessage.success('Verification code resent successfully');
      startCountdown();
    } else {
      ElMessage.error(response.body || 'Failed to resend code');
    }
  } catch (error: any) {
    isLoading.value = false;
    console.error('Resend code failed', error);
    ElMessage.error(error.response?.data?.body?.message || error.response?.data?.message || error.message || 'Failed to resend code, please try again');
  }
};

// 验证并完成注册
const handleVerify = async () => {
  if (!verifyFormRef.value) return;

  try {
    await verifyFormRef.value.validate();
    isLoading.value = true;
    console.log('====== Merchant verification form validated', { ...verifyForm });

    const response = await doRegister({
      email: email.value,
      code: verifyForm.code,
    });

    isLoading.value = false;
    console.log('====== Merchant registration response', response);

    if (response?.statusCodeValue === 200) {
      ElMessage.success('Registration successful! Please login');
      
      // 清除注册信息
      registerStore.clearRegisterInfo();
      
      // 跳转到商家登录页面
      router.push('/merchant/login');
    } else {
      ElMessage.error(response.body || 'Registration failed');
    }
  } catch (error: any) {
    isLoading.value = false;
    console.error('Merchant verification failed', error);
    ElMessage.error(error.response?.data?.body?.message || error.response?.data?.message || error.message || 'Verification failed, please try again');
  }
};

// 组件挂载时检查注册信息
onMounted(() => {
  if (!email.value) {
    ElMessage.warning('Please complete registration first');
    router.push('/merchant/register');
    return;
  }
  
  startCountdown();
});

// 组件卸载时清除定时器
onUnmounted(() => {
  if (countdownTimer) {
    clearInterval(countdownTimer);
    countdownTimer = null;
  }
});
</script>

<style lang="scss">
@import '../styles/VerifyEmail.scss';
</style>


