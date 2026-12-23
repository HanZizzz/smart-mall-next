<template>
  <div class="admin-brands">
    <AdminNavbar />
    <div class="page-header">
      <h1>品牌管理</h1>
      <p>维护品牌主数据，商品发布时关联 brand_id</p>
    </div>
    <div class="toolbar">
      <el-button type="primary" @click="dialogVisible = true">新增品牌</el-button>
      <el-button @click="loadList">刷新</el-button>
    </div>
    <el-table v-loading="loading" :data="list" stripe>
      <el-table-column prop="id" label="ID" width="72" />
      <el-table-column prop="brandCode" label="编码" width="120" />
      <el-table-column prop="name" label="名称" />
      <el-table-column prop="sort" label="排序" width="80" />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">
            {{ row.status === 1 ? "启用" : "禁用" }}
          </el-tag>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" title="新增品牌" width="520px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="品牌编码" required>
          <el-input v-model="form.brandCode" placeholder="如 NIKE" />
        </el-form-item>
        <el-form-item label="品牌名称" required>
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="Logo">
          <el-input v-model="form.logo" placeholder="图片路径" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from "vue";
import { ElMessage } from "element-plus";
import AdminNavbar from "../component/AdminNavbar.vue";
import { createBrand, listBrandsAdmin } from "@/admin/api/brand";

const loading = ref(false);
const submitting = ref(false);
const dialogVisible = ref(false);
const list = ref<any[]>([]);
const form = reactive({
  brandCode: "",
  name: "",
  logo: "",
  description: "",
  sort: 0,
});

const loadList = async () => {
  loading.value = true;
  try {
    const data = await listBrandsAdmin();
    list.value = Array.isArray(data) ? data : [];
  } catch {
    ElMessage.error("加载品牌失败");
  } finally {
    loading.value = false;
  }
};

const submit = async () => {
  if (!form.brandCode || !form.name) {
    ElMessage.warning("请填写编码和名称");
    return;
  }
  submitting.value = true;
  try {
    await createBrand({ ...form });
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
.admin-brands {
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
