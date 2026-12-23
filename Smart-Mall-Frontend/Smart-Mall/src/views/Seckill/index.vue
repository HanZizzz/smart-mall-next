<template>
  <div class="seckill-page">
    <TopBar />
    <NavBar />
    <section class="hero">
      <div class="container">
        <h1>Flash Sale</h1>
        <p>Limited stock · Pay within 15 minutes</p>
      </div>
    </section>
    <section class="container list-section">
      <el-skeleton v-if="loading" :rows="4" animated />
      <el-empty v-else-if="activities.length === 0" description="No active flash sales" />
      <el-row v-else :gutter="24">
        <el-col v-for="act in activities" :key="act.id" :span="8" :xs="24" :md="8">
          <el-card class="seckill-card" shadow="hover">
            <div class="card-head">
              <el-tag type="danger">秒杀</el-tag>
              <span class="code">{{ act.activityCode }}</span>
            </div>
            <h3>{{ act.name }}</h3>
            <p class="price">¥{{ Number(act.activityPrice || 0).toFixed(2) }}</p>
            <p class="time">{{ formatRange(act.startTime, act.endTime) }}</p>
            <el-progress
              :percentage="progressPercent(act)"
              :stroke-width="10"
              status="exception"
            />
            <p class="remain">Remaining: {{ stockMap[act.activityCode]?.remain ?? '—' }}</p>
            <el-button
              type="danger"
              class="buy-btn"
              :loading="ordering === act.activityCode"
              @click="openBuy(act)"
            >
              Grab Now
            </el-button>
            <el-button link type="primary" @click="goProduct(act.productId)">View Product</el-button>
          </el-card>
        </el-col>
      </el-row>
    </section>
    <Footer />

    <el-dialog v-model="buyVisible" title="Seckill Checkout" width="420px">
      <el-form label-width="90px">
        <el-form-item label="Address ID">
          <el-input-number v-model="addressId" :min="1" />
          <p class="hint">Use an address ID from Personal → Addresses</p>
        </el-form-item>
        <el-form-item label="Quantity">
          <el-input-number v-model="quantity" :min="1" :max="1" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="buyVisible = false">Cancel</el-button>
        <el-button type="danger" :loading="ordering !== ''" @click="confirmBuy">Place Order</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from "vue";
import { useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import TopBar from "@/components/TopBar.vue";
import NavBar from "@/components/NavBar.vue";
import Footer from "@/components/Footer.vue";
import type { ActivityVo } from "@/api/activity";
import { getSeckillStock, listSeckillActivities, placeSeckillOrder } from "@/api/seckill";

const router = useRouter();
const loading = ref(true);
const activities = ref<ActivityVo[]>([]);
const stockMap = ref<Record<string, { remain: number }>>({});
const buyVisible = ref(false);
const currentAct = ref<ActivityVo | null>(null);
const addressId = ref(1);
const quantity = ref(1);
const ordering = ref("");

const load = async () => {
  loading.value = true;
  try {
    activities.value = await listSeckillActivities();
    for (const act of activities.value) {
      if (!act.activityCode) continue;
      try {
        const s = await getSeckillStock(act.activityCode);
        stockMap.value[act.activityCode] = { remain: s.remain };
      } catch {
        /* ignore */
      }
    }
  } finally {
    loading.value = false;
  }
};

const progressPercent = (act: ActivityVo) => {
  const limit = act.stockLimit || 0;
  const sold = act.soldCount || 0;
  if (limit <= 0) return 0;
  return Math.min(100, Math.round((sold / limit) * 100));
};

const formatRange = (start?: string, end?: string) => {
  if (!start || !end) return "";
  return `${start.slice(0, 16)} ~ ${end.slice(0, 16)}`;
};

const openBuy = (act: ActivityVo) => {
  currentAct.value = act;
  buyVisible.value = true;
};

const confirmBuy = async () => {
  if (!currentAct.value?.activityCode) return;
  ordering.value = currentAct.value.activityCode;
  try {
    const order = await placeSeckillOrder(currentAct.value.activityCode, addressId.value, quantity.value);
    ElMessage.success(`Order created: ${order.orderNo}`);
    buyVisible.value = false;
    router.push({ path: "/orders" });
  } catch (e: any) {
    ElMessage.error(e?.message || "Seckill failed");
  } finally {
    ordering.value = "";
    load();
  }
};

const goProduct = (id?: number) => {
  if (id) router.push(`/product/${id}`);
};

onMounted(load);
</script>

<style scoped>
.seckill-page {
  min-height: 100vh;
  background: #fafafa;
}
.hero {
  background: linear-gradient(135deg, #ff4d4f, #ff7875);
  color: #fff;
  padding: 48px 0;
  text-align: center;
}
.list-section {
  padding: 32px 16px 64px;
}
.seckill-card {
  margin-bottom: 24px;
}
.card-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}
.price {
  font-size: 24px;
  color: #f56c6c;
  font-weight: 700;
}
.remain {
  margin: 8px 0 12px;
  color: #606266;
}
.buy-btn {
  width: 100%;
  margin-bottom: 8px;
}
.hint {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}
</style>
