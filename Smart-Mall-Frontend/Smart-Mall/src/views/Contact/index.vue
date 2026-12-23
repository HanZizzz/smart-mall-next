<template>
  <div class="contact-page">
    <!-- 顶部欢迎条 -->
    <TopBar />

    <!-- 导航栏组件 -->
    <NavBar />

    <!-- 页面标题 -->
    <!-- <section class="page-header">
      <div class="container">
        <h1 class="page-title">Contact Us</h1>
        <div class="breadcrumb">
          <a href="/">Home</a> / Contact
        </div>
      </div>
    </section> -->

    <!-- 联系信息和表单 -->
    <section class="contact-section">
      <div class="container">
        <el-row :gutter="60">
          <!-- 联系信息 -->
          <el-col :span="12" :xs="24" :sm="24" :md="12">
            <div class="contact-info">
              <h2 class="section-title">Get In Touch</h2>
              <p class="section-description">
                We'd love to hear from you! Whether you have questions about our products,
                need assistance with an order, or just want to say hello, our team is here
                to help.
              </p>

              <div class="info-items">
                <div class="info-item">
                  <div class="info-icon">
                    <el-icon :size="24" color="#ee9ca7"><Location /></el-icon>
                  </div>
                  <div class="info-content">
                    <h4>Address</h4>
                    <p>123 Fashion Street, New York, NY 10001</p>
                  </div>
                </div>

                <div class="info-item">
                  <div class="info-icon">
                    <el-icon :size="24" color="#ee9ca7"><Phone /></el-icon>
                  </div>
                  <div class="info-content">
                    <h4>Phone</h4>
                    <p>+1 (555) 123-4567</p>
                  </div>
                </div>

                <div class="info-item">
                  <div class="info-icon">
                    <el-icon :size="24" color="#ee9ca7"><Message /></el-icon>
                  </div>
                  <div class="info-content">
                    <h4>Email</h4>
                    <p>info@smartmall.com</p>
                  </div>
                </div>

                <div class="info-item">
                  <div class="info-icon">
                    <el-icon :size="24" color="#ee9ca7"><Clock /></el-icon>
                  </div>
                  <div class="info-content">
                    <h4>Hours</h4>
                    <p>Monday - Friday: 9am - 6pm</p>
                    <p>Saturday: 10am - 4pm</p>
                    <p>Sunday: Closed</p>
                  </div>
                </div>
              </div>
            </div>
          </el-col>

          <!-- 联系表单 -->
          <el-col :span="12" :xs="24" :sm="24" :md="12">
            <div class="contact-form">
              <h2 class="section-title">Send Message</h2>
              <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
                <el-form-item label="Name" prop="name">
                  <el-input v-model="form.name" placeholder="Your name" />
                </el-form-item>
                <el-form-item label="Email" prop="email">
                  <el-input v-model="form.email" type="email" placeholder="Your email" />
                </el-form-item>
                <el-form-item label="Subject" prop="subject">
                  <el-input v-model="form.subject" placeholder="Subject" />
                </el-form-item>
                <el-form-item label="Message" prop="message">
                  <el-input
                    v-model="form.message"
                    type="textarea"
                    :rows="4"
                    placeholder="Your message"
                  />
                </el-form-item>
                <el-form-item>
                  <el-button
                    type="primary"
                    size="large"
                    class="btn-gradient"
                    :loading="submitLoading"
                    :disabled="submitLoading"
                    @click="submitForm"
                  >
                    Send Message
                  </el-button>
                </el-form-item>
              </el-form>
            </div>
            
            <!-- 社交媒体链接 -->
            <div class="social-links-section">
              <h4>Follow Us</h4>
              <div class="social-icons">
                <a href="#" class="social-icon">
                  <el-icon :size="20"><Message /></el-icon>
                </a>
                <a href="#" class="social-icon">
                  <el-icon :size="20"><Share /></el-icon>
                </a>
                <a href="#" class="social-icon">
                  <el-icon :size="20"><Star /></el-icon>
                </a>
                <a href="#" class="social-icon">
                  <el-icon :size="20"><Setting /></el-icon>
                </a>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>
    </section>

    <!-- 地图区域 -->
    <section class="map-section">
      <div class="map-container">
        <!-- 这里可以嵌入地图，暂时使用背景色 -->
        <div class="map-placeholder">
          <div class="map-background"></div>
          <div class="map-overlay">
            <h3>Our Location</h3>
            <p>123 Fashion Street, New York, NY 10001</p>
          </div>
        </div>
      </div>
    </section>

    <!-- 页脚 -->
    <Footer />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from "vue";
import { ElMessage } from "element-plus";
import TopBar from "@/components/TopBar.vue";
import NavBar from "@/components/NavBar.vue";
import Footer from "@/components/Footer.vue";
import { contactMail } from "@/api/user";
import {
  Location,
  Phone,
  Message,
  Clock,
  Share,
  Star,
  Setting,
} from "@element-plus/icons-vue";

// 表单数据
const form = reactive({
  name: "",
  email: "",
  subject: "",
  message: "",
});

// 表单验证规则
const rules = {
  name: [{ required: true, message: "Please enter your name", trigger: "blur" }],
  email: [
    { required: true, message: "Please enter your email", trigger: "blur" },
    { type: "email", message: "Please enter a valid email", trigger: "blur" },
  ],
  subject: [{ required: true, message: "Please enter subject", trigger: "blur" }],
  message: [{ required: true, message: "Please enter your message", trigger: "blur" }],
};

// 表单引用
const formRef = ref();
const submitLoading = ref(false);

// 提交表单
const submitForm = () => {
  formRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      if (submitLoading.value) return;

      try {
        submitLoading.value = true;
        const response: any = await contactMail({
          name: form.name,
          email: form.email,
          subject: form.subject,
          message: form.message,
        });

        if (response?.statusCode === "OK" || response?.statusCodeValue === 200) {
          ElMessage.success(response?.body || "留言提交成功，客服将尽快联系您");
          formRef.value?.resetFields();
        } else {
          ElMessage.error(response?.body || "留言提交失败，请稍后重试");
        }
      } catch (error: any) {
        ElMessage.error(error?.response?.data?.body || error?.message || "留言提交失败，请稍后重试");
      } finally {
        submitLoading.value = false;
      }
    } else {
      console.log("Validation failed");
      return false;
    }
  });
};
</script>

<style scoped lang="scss">
@use './styles/index.scss';
</style>
