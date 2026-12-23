<template>
  <div id="app">
    <router-view />
    <FloatingChatWidget />
  </div>
</template>
<script setup lang="ts">
import FloatingChatWidget from "@/components/FloatingChatWidget.vue";
</script>
<style scoped></style>
