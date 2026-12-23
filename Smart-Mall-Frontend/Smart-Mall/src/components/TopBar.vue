<template>
  <div class="top-bar">
    <div class="container">
      <span>Free shipping on orders over $100</span>
      <div class="top-links">
        <el-link type="info" :underline="'never'" href="#">Help</el-link>
        <span class="divider">|</span>
        <el-link type="info" :underline="'never'" href="#">Track Order</el-link>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
// TopBar 组件
</script>

<style scoped lang="scss">
@use '@/styles/mixins.scss' as *;

.top-bar {
  background: $color-text !important;
  color: rgba(255, 255, 255, 0.8) !important;
  padding: 10px 0 !important;
  font-size: 12px !important;
  letter-spacing: 0.5px !important;
  font-family: $font-family-base !important;
  line-height: 1.6 !important;

  .container {
    @include flex-between;
    max-width: 1320px !important;
    margin: 0 auto !important;
    padding: 0 20px !important;
    width: 100% !important;
    box-sizing: border-box !important;

    @include respond-to(sm) {
      padding: 0 16px !important;
    }

    @include respond-to(xs) {
      padding: 0 12px !important;
    }
  }

  .top-links {
    @include flex-center;
    gap: 16px !important;

    .divider {
      opacity: 0.3 !important;
    }

    .el-link {
      color: rgba(255, 255, 255, 0.8) !important;
      font-size: 12px !important;
      transition: color 0.3s ease !important;

      &:hover {
        color: white !important;
      }
    }
  }
}
</style>