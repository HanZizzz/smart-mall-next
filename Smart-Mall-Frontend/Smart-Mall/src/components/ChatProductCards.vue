<template>
  <div v-if="items.length" class="chat-product-cards">
    <router-link
      v-for="item in items"
      :key="item.productId"
      :to="item.productPath"
      class="product-card"
    >
      <div class="product-image">
        <img :src="resolveImage(item.mainImage)" :alt="item.name" @error="onImageError" />
      </div>
      <div class="product-meta">
        <p class="product-name">{{ item.name }}</p>
        <p v-if="item.price != null" class="product-price">¥{{ item.price }}</p>
      </div>
    </router-link>
  </div>
</template>

<script setup lang="ts">
import type { ChatRecommendedProductVo } from "@/api/chat";

defineProps<{
  items: ChatRecommendedProductVo[];
}>();

const fallbackImage = "/placeholder.jpg";
const imgBaseUrl = import.meta.env.VITE_IMG_BASE_URL || "";

const resolveImage = (path?: string) => {
  if (!path) return fallbackImage;
  if (path.startsWith("http") || path.startsWith("data:")) return path;
  return `${imgBaseUrl}${path}`;
};

const onImageError = (e: Event) => {
  const target = e.target as HTMLImageElement;
  if (target) target.src = fallbackImage;
};
</script>

<style scoped lang="scss">
@use "@/styles/variables.scss" as *;

.chat-product-cards {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-top: 12px;
}

.product-card {
  display: flex;
  gap: 12px;
  padding: 10px;
  border: 1px solid rgba(0, 0, 0, 0.06);
  border-radius: 2px;
  text-decoration: none;
  color: inherit;
  background: $color-white;
  transition: border-color 0.25s ease, background 0.25s ease;

  &:hover {
    border-color: rgba(0, 0, 0, 0.16);
    background: #fafafa;
  }
}

.product-image {
  width: 56px;
  height: 56px;
  flex-shrink: 0;
  overflow: hidden;
  background: #f5f5f5;

  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
}

.product-meta {
  min-width: 0;
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 4px;
}

.product-name {
  margin: 0;
  font-size: $font-size-sm;
  font-weight: 400;
  color: $color-text;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.product-price {
  margin: 0;
  font-size: $font-size-xs;
  letter-spacing: 0.3px;
  color: $color-text-secondary;
}
</style>
