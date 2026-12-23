<template>
  <div class="notify-page">
    <TopBar />
    <NavBar />
    <main class="container">
      <h1>Notifications</h1>
      <el-skeleton v-if="loading" :rows="4" animated />
      <el-empty v-else-if="items.length === 0" description="No notifications" />
      <el-card v-for="n in items" :key="n.id" class="notify-card" :class="{ unread: n.readFlag === 0 }">
        <div class="head">
          <strong>{{ n.title }}</strong>
          <span class="time">{{ n.createTime?.replace("T", " ").slice(0, 19) }}</span>
        </div>
        <p>{{ n.content }}</p>
        <el-button v-if="n.readFlag === 0" size="small" link @click="markRead(n.id)">Mark read</el-button>
      </el-card>
    </main>
    <Footer />
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from "vue";
import TopBar from "@/components/TopBar.vue";
import NavBar from "@/components/NavBar.vue";
import Footer from "@/components/Footer.vue";
import { listNotifications, markNotificationRead, type UserNotification } from "@/api/notification";

const loading = ref(true);
const items = ref<UserNotification[]>([]);

const load = async () => {
  loading.value = true;
  try {
    const page = await listNotifications(1, 50);
    items.value = page.content || [];
  } finally {
    loading.value = false;
  }
};

const markRead = async (id: number) => {
  await markNotificationRead(id);
  await load();
  window.dispatchEvent(new CustomEvent("notification-changed"));
};

onMounted(load);
</script>

<style scoped>
.notify-page {
  min-height: 100vh;
  background: #fafafa;
}
.container {
  max-width: 720px;
  margin: 0 auto;
  padding: 32px 16px 64px;
}
.notify-card {
  margin-bottom: 12px;
}
.notify-card.unread {
  border-left: 3px solid #409eff;
}
.head {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
}
.time {
  color: #909399;
  font-size: 12px;
}
</style>
