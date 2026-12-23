<template>
  <div class="lookbook-page">
    <TopBar />
    <NavBar />

    <section class="lookbook-hero">
      <div class="container">
        <p class="hero-kicker">Lookbook</p>
        <h1 class="hero-title">Crafted Stories For Every Home</h1>
        <p class="hero-desc">
          我们将材质、工艺与生活场景结合，形成一册持续更新的品牌内容。
          在这里，你看到的不只是商品，更是每一种风格背后的生活方式。
        </p>
      </div>
    </section>

    <section class="brand-story">
      <div class="container story-grid">
        <div class="story-text">
          <h2>品牌故事</h2>
          <p>
            SmartMall
            起源于一个简单的想法：让好设计回归真实生活。我们和长期合作的工坊一起，
            打磨每一件产品的材质触感、比例关系与使用体验，希望它不仅“好看”，更能“好用”。
          </p>
          <p>
            从木作、织物到陶器，我们坚持以可持续材料与可追溯工艺作为底层标准，
            让每一次购买都能连接到更长久的价值。
          </p>
        </div>
        <div class="story-image">
          <el-image :src="staticImg('plant.jpg')" fit="cover" />
        </div>
      </div>
    </section>

    <section class="lookbook-chapters">
      <div class="container">
        <h2 class="section-title">风格章节</h2>
        <el-row :gutter="24">
          <el-col
            :span="8"
            :xs="24"
            :sm="12"
            :md="8"
            v-for="chapter in chapters"
            :key="chapter.title"
          >
            <el-card
              class="chapter-card"
              shadow="hover"
              :body-style="{ padding: '0' }"
            >
              <el-image
                :src="chapter.image"
                fit="cover"
                class="chapter-image"
              />
              <div class="chapter-content">
                <h3>{{ chapter.title }}</h3>
                <p>{{ chapter.desc }}</p>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </section>

    <Footer />
  </div>
</template>

<script setup lang="ts">
import { ref } from "vue";
import TopBar from "@/components/TopBar.vue";
import NavBar from "@/components/NavBar.vue";
import Footer from "@/components/Footer.vue";

const staticImg = (name: string) => `${import.meta.env.BASE_URL}assets/img/${encodeURIComponent(name)}`;

const chapters = ref([
  {
    title: "Warm Minimal",
    desc: "以浅木色和低饱和织物为主，打造安静耐看的日常空间。",
    image: staticImg("Modern Nature.jpg"),
  },
  {
    title: "Crafted Texture",
    desc: "强调手工纹理与材质对比，让每个角落都更有细节。",
    image: staticImg("photo-WoolSweater.jpg"),
  },
  {
    title: "Modern Nature",
    desc: "把自然色系和现代线条融合，形成松弛但有秩序的氛围。",
    image: staticImg("summer designs.jpg"),
  },
]);
</script>

<style scoped lang="scss">
@use "./styles/index.scss";
</style>
