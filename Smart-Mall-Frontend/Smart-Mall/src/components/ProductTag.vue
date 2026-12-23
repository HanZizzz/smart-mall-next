<template>
  <el-tag
    v-if="tag"
    :type="tag === 'Sale' ? 'danger' : 'success'"
    effect="dark"
    class="product-tag"
  >
    {{ tag }}
  </el-tag>
</template>

<script setup lang="ts">
const props = defineProps<{
  tag: string | null | undefined
}>();
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.product-tag {
  position: absolute;
  top: 12px;
  left: 12px;
  font-size: 11px;
  font-weight: 600;
  letter-spacing: 1px;
  padding: 6px 14px;
  border-radius: $border-radius-sm;
  box-shadow: $shadow-sm;
  transition: $transition-base;
  text-transform: uppercase;
  
  &.el-tag--danger {
    background: $color-primary;
    border: none;
    color: white;
  }
  
  &.el-tag--success {
    background: $color-dark;
    border: none;
    color: white;
  }
  
  &:hover {
    transform: translateY(-2px);
    box-shadow: $shadow-md;
  }
}
</style>