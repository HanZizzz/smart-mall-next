<template>
  <div class="tracking-page">
    <TopBar />
    <NavBar />
    <main class="container">
      <el-page-header @back="goBack" content="Order Tracking" />
      <el-skeleton v-if="loading" :rows="5" animated />
      <template v-else-if="tracking">
        <el-card class="summary">
          <p><strong>Order:</strong> {{ tracking.orderNo }}</p>
          <p><strong>Carrier:</strong> {{ tracking.carrierName }} ({{ tracking.trackingNo }})</p>
          <p v-if="tracking.etaDate"><strong>ETA:</strong> {{ tracking.etaDate }}</p>
        </el-card>
        <el-timeline class="timeline">
          <el-timeline-item
            v-for="(t, i) in tracking.traces"
            :key="i"
            :timestamp="formatTime(t.traceTime)"
            placement="top"
          >
            <p>{{ t.description }}</p>
            <p v-if="t.location" class="loc">{{ t.location }}</p>
          </el-timeline-item>
        </el-timeline>
      </template>
      <el-empty v-else description="No tracking info yet. Shipment may be pending." />
    </main>
    <Footer />
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import TopBar from "@/components/TopBar.vue";
import NavBar from "@/components/NavBar.vue";
import Footer from "@/components/Footer.vue";
import { getOrderTracking, type LogisticsTracking } from "@/api/rma";

const route = useRoute();
const router = useRouter();
const loading = ref(true);
const tracking = ref<LogisticsTracking | null>(null);

const orderNo = route.params.orderNo as string;

const load = async () => {
  loading.value = true;
  try {
    tracking.value = await getOrderTracking(orderNo);
  } finally {
    loading.value = false;
  }
};

const formatTime = (t: string) => (t ? t.replace("T", " ").slice(0, 19) : "");

const goBack = () => router.push("/orders");

onMounted(load);
</script>

<style scoped>
.tracking-page {
  min-height: 100vh;
  background: #f5f5f5;
}
.container {
  max-width: 800px;
  margin: 0 auto;
  padding: 24px 16px 64px;
}
.summary {
  margin: 24px 0;
}
.timeline {
  margin-top: 24px;
}
.loc {
  color: #909399;
  font-size: 13px;
}
</style>
