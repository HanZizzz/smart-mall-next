<template>
  <div class="about-page">
    <!-- 顶部欢迎条 -->
    <TopBar />

    <!-- 导航栏组件 -->
    <NavBar />

    <!-- 页面标题 -->
    <!-- <section class="page-header">
      <div class="container">
        <h1 class="page-title">About Us</h1>
        <div class="breadcrumb">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item><a href="/">Home</a></el-breadcrumb-item>
            <el-breadcrumb-item>About</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
      </div>
    </section> -->

    <!-- 关于我们 -->
    <section class="about-section">
      <div class="container">
        <el-row :gutter="40">
          <el-col :span="12">
            <div class="about-image-container">
              <div class="about-image main">
                <el-image
                  src="https://images.unsplash.com/photo-1459411552884-841db9b3cc2a?w=500&h=600&fit=crop"
                  fit="cover"
                />
              </div>
              <div class="about-image secondary">
                <el-image
                  src="https://images.unsplash.com/photo-1565193566173-7a0ee3dbe261?w=400&h=500&fit=crop"
                  fit="cover"
                />
              </div>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="about-content">
              <span class="section-subtitle">Our Story</span>
              <h2 class="section-title">Crafted with Passion</h2>
              <p class="about-text">
                At SmartMall, we believe that every home deserves beautiful, handcrafted
                pieces that tell a story. Our curated collection brings together talented
                artisans from around the world, each piece reflecting hours of dedicated
                craftsmanship.
              </p>
              <p class="about-text">
                From the initial sketch to the final polish, we ensure every item meets
                our exacting standards of quality and design. Our mission is to make
                unique, high-quality home decor accessible to everyone.
              </p>
              <div class="about-stats">
                <el-row :gutter="30">
                  <el-col :span="8">
                    <div class="stat-item">
                      <h3 class="stat-number">100+</h3>
                      <p class="stat-label">Artisans</p>
                    </div>
                  </el-col>
                  <el-col :span="8">
                    <div class="stat-item">
                      <h3 class="stat-number">500+</h3>
                      <p class="stat-label">Products</p>
                    </div>
                  </el-col>
                  <el-col :span="8">
                    <div class="stat-item">
                      <h3 class="stat-number">20k+</h3>
                      <p class="stat-label">Happy Customers</p>
                    </div>
                  </el-col>
                </el-row>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>
    </section>

    <!-- 我们的理念 -->
    <section class="values-section">
      <div class="container">
        <div class="section-header center">
          <span class="section-subtitle">Our Values</span>
          <h2 class="section-title">What We Stand For</h2>
        </div>
        <el-row :gutter="30">
          <el-col :span="8" :xs="24" :sm="12" :md="8">
            <div class="value-card">
              <div class="value-icon">
                <el-icon :size="48" color="#ee9ca7"><Star /></el-icon>
              </div>
              <h3 class="value-title">Quality Craftsmanship</h3>
              <p class="value-description">
                We partner with skilled artisans who take pride in their work, ensuring
                every piece meets our high standards.
              </p>
            </div>
          </el-col>
          <el-col :span="8" :xs="24" :sm="12" :md="8">
            <div class="value-card">
              <div class="value-icon">
                <el-icon :size="48" color="#ee9ca7"><View /></el-icon>
              </div>
              <h3 class="value-title">Sustainable Practices</h3>
              <p class="value-description">
                We prioritize eco-friendly materials and ethical production methods to
                minimize our environmental impact.
              </p>
            </div>
          </el-col>
          <el-col :span="8" :xs="24" :sm="12" :md="8">
            <div class="value-card">
              <div class="value-icon">
                <el-icon :size="48" color="#ee9ca7"><ShoppingCart /></el-icon>
              </div>
              <h3 class="value-title">Customer Satisfaction</h3>
              <p class="value-description">
                We're committed to providing exceptional service and ensuring our
                customers love their purchases.
              </p>
            </div>
          </el-col>
        </el-row>
      </div>
    </section>

    <!-- 团队成员 -->
    <section class="team-section">
      <div class="container">
        <div class="section-header center">
          <span class="section-subtitle">Our Team</span>
          <h2 class="section-title">Meet the Team</h2>
        </div>
        <el-row :gutter="30">
          <el-col
            :span="6"
            :xs="24"
            :sm="12"
            :md="6"
            v-for="member in teamMembers"
            :key="member.id"
          >
            <div class="team-card">
              <el-image :src="member.image" fit="cover" class="team-image" />
              <div class="team-info">
                <h4 class="team-name">{{ member.name }}</h4>
                <p class="team-position">{{ member.position }}</p>
                <div class="team-social">
                  <el-button :icon="Share" class="social-btn" />
                  <el-button :icon="Message" class="social-btn" />
                  <el-button :icon="Link" class="social-btn" />
                </div>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>
    </section>

    <!-- 底部区域 -->
    <Footer />
  </div>
</template>

<script setup lang="ts">
import { ref } from "vue";
import { Star, View, ShoppingCart, Share, Message, Link } from "@element-plus/icons-vue";
import NavBar from "@/components/NavBar.vue";
import Footer from "@/components/Footer.vue";
import TopBar from "@/components/TopBar.vue";

const teamImage = (name: string) =>
  `${import.meta.env.BASE_URL}assets/OurTeam/${encodeURIComponent(name)}`;

// 团队成员数据
const teamMembers = ref([
  {
    id: 1,
    name: "Jane Smith",
    position: "Founder & CEO",
    image: teamImage("Jane Smith.jpg"),
  },
  {
    id: 2,
    name: "John Doe",
    position: "Head of Design",
    image: teamImage("John Doe.jpg"),
  },
  {
    id: 3,
    name: "Sarah Johnson",
    position: "Operations Manager",
    image: teamImage("Sarah Johnson.jpg"),
  },
  {
    id: 4,
    name: "Michael Brown",
    position: "Marketing Director",
    image: teamImage("Michael Brown.jpg"),
  },
]);
</script>

<style scoped lang="scss">
@use './styles/index.scss';

// 确保社交按钮样式正确应用
:deep(.social-btn) {
  width: 36px !important;
  height: 36px !important;
  padding: 0 !important;
  border-radius: 50% !important;
  display: inline-flex !important;
  align-items: center !important;
  justify-content: center !important;

  .el-icon {
    font-size: 16px !important;
  }
}
</style>
