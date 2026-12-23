<template>
  <div class="admin-product-skus">
    <AdminNavbar />

    <div class="skus-header">
      <h1 class="header-title">SKU 管理</h1>
      <p class="header-subtitle">
        按商品维护规格编码、价格与库存；前台加购使用 SKU 编码（sku_code）
      </p>
    </div>

    <div class="skus-toolbar">
      <div class="toolbar-left">
        <el-select
          v-model="selectedProductId"
          filterable
          remote
          reserve-keyword
          placeholder="搜索并选择商品"
          class="product-select"
          :remote-method="searchProducts"
          :loading="productSearchLoading"
          clearable
          @change="onProductChange"
        >
          <el-option
            v-for="p in productOptions"
            :key="p.id"
            :label="`${p.name} (ID:${p.id})`"
            :value="p.id"
          />
        </el-select>
        <el-tag v-if="selectedProduct" type="info" effect="plain">
          SPU: {{ selectedProduct.spuCode || "—" }} · 基准价 ¥{{ selectedProduct.price }}
        </el-tag>
      </div>
      <div class="toolbar-right">
        <el-button :icon="Refresh" :loading="loading" @click="loadSkus">刷新</el-button>
        <el-button
          type="primary"
          :icon="Plus"
          :disabled="!selectedProductId"
          @click="openCreateDialog"
        >
          新增 SKU
        </el-button>
      </div>
    </div>

    <div class="skus-table-wrap" v-loading="loading">
      <el-empty
        v-if="!selectedProductId"
        description="请先选择商品"
      />
      <template v-else>
        <el-table v-if="skuList.length" :data="skuList" stripe style="width: 100%">
          <el-table-column prop="id" label="ID" width="72" />
          <el-table-column prop="skuCode" label="SKU 编码" width="140" />
          <el-table-column label="规格" min-width="160">
            <template #default="{ row }">
              <span class="spec-preview">{{ formatSpec(row.specJson) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="售价" width="100">
            <template #default="{ row }">¥{{ row.price }}</template>
          </el-table-column>
          <el-table-column prop="stock" label="库存" width="80" />
          <el-table-column label="图片" width="80">
            <template #default="{ row }">
              <el-image
                v-if="resolveImage(row.image)"
                :src="resolveImage(row.image)"
                fit="cover"
                class="sku-image"
              />
              <span v-else>—</span>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="90">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'info'" effect="plain">
                {{ row.status === 1 ? "启用" : "禁用" }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-else description="该商品暂无 SKU，点击「新增 SKU」创建" />
      </template>
    </div>

    <el-dialog
      v-model="dialogVisible"
      title="新增 SKU"
      width="560px"
      :close-on-click-modal="false"
      @closed="resetForm"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="所属商品">
          <el-input :model-value="selectedProduct?.name" disabled />
        </el-form-item>
        <el-form-item label="SKU 编码" prop="skuCode">
          <el-input
            v-model="form.skuCode"
            placeholder="如 P1-RED-M（保存时转大写）"
            maxlength="50"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="规格 JSON" prop="specJson">
          <el-input
            v-model="form.specJson"
            type="textarea"
            :rows="3"
            placeholder='{"颜色":"红","尺码":"M"}'
          />
          <span class="form-hint">合法 JSON 对象，键为规格名</span>
        </el-form-item>
        <el-form-item label="售价" prop="price">
          <el-input-number
            v-model="form.price"
            :min="0.01"
            :precision="2"
            :step="1"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="库存" prop="stock">
          <el-input-number
            v-model="form.stock"
            :min="0"
            :step="1"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="图片路径" prop="image">
          <el-input
            v-model="form.image"
            placeholder="可选，如 /uploads/xxx.jpg（相对路径）"
            clearable
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="submitCreate">
          创建
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, watch } from "vue";
import { useRoute } from "vue-router";
import { ElMessage, type FormInstance, type FormRules } from "element-plus";
import { Plus, Refresh } from "@element-plus/icons-vue";
import AdminNavbar from "../component/AdminNavbar.vue";
import adminRequest from "@/admin/utils/request";
import {
  listProductSkus,
  createProductSku,
  type ProductSkuVo,
} from "@/admin/api/productSku";

interface ProductOption {
  id: number;
  name: string;
  spuCode?: string;
  price?: number;
}

const route = useRoute();
const imgBase = import.meta.env.VITE_IMG_BASE_URL || "";

const loading = ref(false);
const submitLoading = ref(false);
const productSearchLoading = ref(false);
const dialogVisible = ref(false);
const selectedProductId = ref<number | undefined>();
const productOptions = ref<ProductOption[]>([]);
const skuList = ref<ProductSkuVo[]>([]);
const formRef = ref<FormInstance>();

const form = reactive({
  skuCode: "",
  specJson: '{"颜色":"","尺码":""}',
  price: 0,
  stock: 0,
  image: "",
});

const validateSpecJson = (_rule: unknown, value: string, callback: (e?: Error) => void) => {
  if (!value?.trim()) {
    callback(new Error("请填写规格 JSON"));
    return;
  }
  try {
    const obj = JSON.parse(value);
    if (typeof obj !== "object" || obj === null || Array.isArray(obj)) {
      callback(new Error("规格须为 JSON 对象"));
      return;
    }
    callback();
  } catch {
    callback(new Error("规格 JSON 格式不正确"));
  }
};

const formRules: FormRules = {
  skuCode: [
    { required: true, message: "请输入 SKU 编码", trigger: "blur" },
    { min: 2, max: 50, message: "长度 2–50", trigger: "blur" },
  ],
  specJson: [{ validator: validateSpecJson, trigger: "blur" }],
  price: [{ required: true, message: "请输入售价", trigger: "blur" }],
  stock: [{ required: true, message: "请输入库存", trigger: "blur" }],
};

const selectedProduct = computed(() =>
  productOptions.value.find((p) => p.id === selectedProductId.value)
);

const formatSpec = (specJson: string) => {
  try {
    const spec = JSON.parse(specJson);
    return Object.entries(spec)
      .map(([k, v]) => `${k}:${v}`)
      .join(" / ");
  } catch {
    return specJson;
  }
};

const resolveImage = (path?: string) => {
  if (!path) return "";
  if (path.startsWith("http")) return path;
  return `${imgBase}${path}`;
};

const searchProducts = async (query: string) => {
  productSearchLoading.value = true;
  try {
    const params: Record<string, unknown> = {
      pageNum: 1,
      pageSize: 50,
    };
    if (query?.trim()) {
      params.description = query.trim();
    }
    const response = await adminRequest.get("/product/conditions-a", { params });
    const payload = response as { records?: ProductOption[]; data?: { records?: ProductOption[] } };
    const { records } = payload.data || payload;
    productOptions.value = records || [];
  } catch {
    ElMessage.error("搜索商品失败");
  } finally {
    productSearchLoading.value = false;
  }
};

const ensureProductInOptions = async (productId: number) => {
  if (productOptions.value.some((p) => p.id === productId)) return;
  try {
    const response = await adminRequest.get("/product/conditions-a", {
      params: { pageNum: 1, pageSize: 1, id: productId },
    });
    const payload = response as { records?: ProductOption[]; data?: { records?: ProductOption[] } };
    const { records } = payload.data || payload;
    if (records?.length) {
      productOptions.value = [...productOptions.value, ...records];
    }
  } catch {
    /* ignore */
  }
};

const loadSkus = async () => {
  if (!selectedProductId.value) {
    skuList.value = [];
    return;
  }
  loading.value = true;
  try {
    const list = await listProductSkus(selectedProductId.value);
    skuList.value = Array.isArray(list) ? list : [];
  } catch (e: unknown) {
    console.error(e);
    ElMessage.error("加载 SKU 列表失败");
    skuList.value = [];
  } finally {
    loading.value = false;
  }
};

const onProductChange = () => {
  loadSkus();
};

const openCreateDialog = () => {
  if (!selectedProductId.value) {
    ElMessage.warning("请先选择商品");
    return;
  }
  const p = selectedProduct.value;
  form.price = p?.price ?? 0;
  form.stock = 0;
  form.skuCode = "";
  form.specJson = '{"颜色":"","尺码":""}';
  form.image = "";
  dialogVisible.value = true;
};

const resetForm = () => {
  formRef.value?.resetFields();
};

const submitCreate = async () => {
  if (!selectedProductId.value) return;
  const valid = await formRef.value?.validate().catch(() => false);
  if (!valid) return;

  submitLoading.value = true;
  try {
    await createProductSku({
      productId: selectedProductId.value,
      skuCode: form.skuCode.trim(),
      specJson: form.specJson.trim(),
      price: form.price,
      stock: form.stock,
      image: form.image?.trim() || undefined,
    });
    ElMessage.success("SKU 创建成功");
    dialogVisible.value = false;
    await loadSkus();
  } catch (e: unknown) {
    const msg =
      (e as { body?: string; message?: string })?.body ||
      (e as Error)?.message ||
      "创建失败";
    ElMessage.error(typeof msg === "string" ? msg : "创建 SKU 失败");
  } finally {
    submitLoading.value = false;
  }
};

watch(
  () => route.query.productId,
  async (id) => {
    if (!id) return;
    const pid = Number(id);
    if (!Number.isFinite(pid)) return;
    await ensureProductInOptions(pid);
    selectedProductId.value = pid;
    await loadSkus();
  },
  { immediate: true }
);

onMounted(async () => {
  await searchProducts("");
  const qid = route.query.productId;
  if (!qid) return;
  const pid = Number(qid);
  if (Number.isFinite(pid) && !selectedProductId.value) {
    selectedProductId.value = pid;
    await loadSkus();
  }
});
</script>

<style lang="scss">
@import "../styles/product-skus.scss";
</style>
