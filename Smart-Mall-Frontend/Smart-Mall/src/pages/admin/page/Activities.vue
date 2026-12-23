<template>
  <div class="admin-activities">
    <AdminNavbar />
    <div class="page-header">
      <h1>营销活动</h1>
      <p>秒杀 / 满减 / 团购（结算时自动试算满减与秒杀价）</p>
    </div>
    <div class="toolbar">
      <el-button type="primary" @click="dialogVisible = true">新建活动</el-button>
      <el-button @click="loadList">刷新</el-button>
    </div>
    <el-table v-loading="loading" :data="list" stripe>
      <el-table-column prop="activityCode" label="编码" width="110" />
      <el-table-column prop="name" label="名称" min-width="120" />
      <el-table-column label="类型" width="90">
        <template #default="{ row }">{{ typeLabel(row.activityType) }}</template>
      </el-table-column>
      <el-table-column prop="productId" label="商品ID" width="90" />
      <el-table-column prop="activityPrice" label="活动价" width="90" />
      <el-table-column prop="minAmount" label="满减门槛" width="100" />
      <el-table-column prop="discountAmount" label="减免" width="80" />
      <el-table-column prop="soldCount" label="已售" width="70" />
      <el-table-column prop="startTime" label="开始" width="160" />
      <el-table-column prop="endTime" label="结束" width="160" />
    </el-table>

    <el-dialog v-model="dialogVisible" title="新建活动" width="640px">
      <el-form :model="form" label-width="110px">
        <el-form-item label="活动编码" required>
          <el-input v-model="form.activityCode" />
        </el-form-item>
        <el-form-item label="活动名称" required>
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="类型" required>
          <el-select v-model="form.activityType" style="width: 100%">
            <el-option :value="1" label="秒杀" />
            <el-option :value="2" label="满减" />
            <el-option :value="3" label="团购" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="form.activityType !== 2" label="商品ID">
          <el-input-number v-model="form.productId" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item v-if="form.activityType !== 2" label="活动价">
          <el-input-number v-model="form.activityPrice" :min="0.01" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item v-if="form.activityType === 1" label="活动库存">
          <el-input-number v-model="form.stockLimit" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item v-if="form.activityType === 2" label="满减门槛">
          <el-input-number v-model="form.minAmount" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item v-if="form.activityType === 2" label="减免金额">
          <el-input-number v-model="form.discountAmount" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item v-if="form.activityType === 3" label="成团人数">
          <el-input-number v-model="form.groupSize" :min="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="开始时间">
          <el-date-picker v-model="form.startTime" type="datetime" style="width: 100%" />
        </el-form-item>
        <el-form-item label="结束时间">
          <el-date-picker v-model="form.endTime" type="datetime" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submit">创建</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from "vue";
import { ElMessage } from "element-plus";
import AdminNavbar from "../component/AdminNavbar.vue";
import { createActivity, listActivitiesAdmin } from "@/admin/api/activity";

const loading = ref(false);
const submitting = ref(false);
const dialogVisible = ref(false);
const list = ref<any[]>([]);

const defaultEnd = new Date("2030-12-31T23:59:59");
const form = reactive<any>({
  activityCode: "",
  name: "",
  activityType: 1,
  productId: 1,
  activityPrice: 99,
  stockLimit: 100,
  minAmount: 100,
  discountAmount: 10,
  groupSize: 2,
  groupDurationHours: 24,
  startTime: new Date(),
  endTime: defaultEnd,
});

const typeLabel = (t: number) => ({ 1: "秒杀", 2: "满减", 3: "团购" }[t] || t);

const loadList = async () => {
  loading.value = true;
  try {
    const data = await listActivitiesAdmin();
    list.value = Array.isArray(data) ? data : [];
  } catch {
    ElMessage.error("加载活动失败");
  } finally {
    loading.value = false;
  }
};

const submit = async () => {
  submitting.value = true;
  try {
    const payload = { ...form };
    if (payload.startTime instanceof Date) {
      payload.startTime = payload.startTime.toISOString().slice(0, 19).replace("T", " ");
    }
    if (payload.endTime instanceof Date) {
      payload.endTime = payload.endTime.toISOString().slice(0, 19).replace("T", " ");
    }
    await createActivity(payload);
    ElMessage.success("创建成功");
    dialogVisible.value = false;
    await loadList();
  } catch (e: any) {
    ElMessage.error(e?.body || e?.message || "创建失败");
  } finally {
    submitting.value = false;
  }
};

onMounted(loadList);
</script>

<style scoped lang="scss">
.admin-activities {
  padding: 90px 24px 24px;
  .page-header h1 {
    margin: 0 0 8px;
    font-weight: 400;
  }
  .toolbar {
    margin: 16px 0;
    display: flex;
    gap: 12px;
  }
}
</style>
