<template>
  <div class="admin-products">
    <!-- 管理员导航栏 -->
    <AdminNavbar />

    <!-- 页面内容 -->
    <!-- 页面标题 -->
    <div class="products-header">
      <h1 class="header-title">商品管理</h1>
      <p class="header-subtitle">管理所有商品信息，包括添加、编辑和删除商品</p>
    </div>

    <!-- 工具栏 -->
    <div class="products-toolbar">
      <div class="toolbar-left">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索商品名称、SPU..."
          prefix-icon="Search"
          clearable
          class="search-input"
          size="default"
          @keyup.enter="handleSearch"
        >
          <template #append>
            <el-button :icon="Search" @click="handleSearch" />
          </template>
        </el-input>

        <!-- <el-select
          v-model="statusFilter"
          placeholder="商品状态"
          clearable
          class="category-select"
          style="width: 150px"
          size="default"
        >
          <el-option label="全部" value="" />
          <el-option label="上架" value="active" />
          <el-option label="下架" value="inactive" />
          <el-option label="审核中" value="pending" />
        </el-select> -->

        <!-- <el-select
          v-model="categoryFilter"
          placeholder="商品分类"
          clearable
          class="category-select"
          style="width: 150px"
          size="default"
        >
          <el-option label="全部分类" value="" />
          <el-option label="电子产品" value="electronics" />
          <el-option label="服装服饰" value="clothing" />
          <el-option label="家居用品" value="home" />
          <el-option label="食品饮料" value="food" />
          <el-option label="其他" value="other" />
        </el-select> -->
      </div>

      <div class="toolbar-right">
        <el-button type="info" :icon="Refresh" @click="handleRefresh" :loading="loading">
          刷新
        </el-button>
        <el-button type="primary" :icon="Plus" @click="handleAddProduct">
          添加商品
        </el-button>
      </div>
    </div>

    <!-- 商品列表 -->
    <div class="products-table" v-loading="loading">
      <el-table
        v-if="products.length > 0"
        :data="products"
        stripe
        style="width: 100%"
        v-loading="loading"
        :loading="loading"
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="商品图片" width="100" class-name="product-image-cell">
          <template #default="{ row }">
            <el-image
              :src="row.image"
              :preview-src-list="row.images"
              fit="cover"
              class="product-image"
            />
          </template>
        </el-table-column>
        <el-table-column
          prop="name"
          label="商品名称"
          min-width="150"
          class-name="product-name-cell"
        >
          <template #default="{ row }">
            <el-link
              :href="`/product/${row.id}`"
              target="_blank"
              class="product-name-link"
            >
              {{ row.name }}
            </el-link>
          </template>
        </el-table-column>
        <el-table-column prop="spuCode" label="SPU" width="120" />
        <el-table-column prop="categoryName" label="分类" width="100" />
        <el-table-column
          prop="price"
          label="价格"
          width="120"
          class-name="product-price-cell"
        >
          <template #default="{ row }">
            <span class="price-text">¥{{ row.price }}</span>
            <span v-if="row.originalPrice" class="original-price"
              >¥{{ row.originalPrice }}</span
            >
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="80" />
        <el-table-column prop="createByName" label="创建人" width="100" />
        <el-table-column prop="brand" label="品牌" width="100" />
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column prop="updateTime" label="更新时间" width="160" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag
              :type="getStatusTagType(row.status)"
              effect="plain"
              class="status-badge"
            >
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column fixed="right" class-name="product-actions-cell" width="320">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">
              编辑
            </el-button>
            <el-button type="warning" size="small" plain @click="handleManageSku(row)">
              SKU
            </el-button>
            <el-button type="success" size="small" @click="handleView(row)">
              查看
            </el-button>
            <el-button
              :type="row.status === 'active' ? 'warning' : 'success'"
              size="small"
              @click="handleToggleStatus(row)"
            >
              {{ row.status === "active" ? "下架" : "上架" }}
            </el-button>
            <!-- <el-button type="danger" size="small" @click="handleDelete(row)">
              删除
            </el-button> -->
          </template>
        </el-table-column>
      </el-table>

      <!-- 空状态 -->
      <div v-else class="empty-state">
        <div class="empty-icon">
          <el-icon :size="64">
            <Box />
          </el-icon>
        </div>
        <h3 class="empty-title">暂无商品</h3>
        <p class="empty-desc">点击"添加商品"按钮开始添加商品</p>
        <el-button type="primary" @click="handleAddProduct"> 添加商品 </el-button>
      </div>

      <!-- 分页 -->
      <div class="table-footer">
        <div class="total-info">
          共 <span class="total-count">{{ total }}</span> 件商品
        </div>
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </div>

    <!-- 添加/编辑商品弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑商品' : '添加商品'"
      width="800px"
      class="add-product-modal"
      :close-on-click-modal="false"
      @close="resetForm"
    >
      <div class="product-form">
        <el-form
          ref="productFormRef"
          :model="productForm"
          :rules="productFormRules"
          label-width="100px"
        >
          <div class="form-row">
            <div class="form-column">
              <el-form-item label="商品名称" prop="name">
                <el-input
                  v-model="productForm.name"
                  placeholder="请输入商品名称"
                  maxlength="100"
                  show-word-limit
                />
              </el-form-item>

              <el-form-item label="SPU" prop="spuCode">
                <el-input
                  v-model="productForm.spuCode"
                  placeholder="请输入商品SPU编码"
                  maxlength="50"
                  show-word-limit
                />
              </el-form-item>

              <el-form-item label="分类" prop="categoryId">
                <el-select
                  v-model="productForm.categoryId"
                  placeholder="请选择商品分类"
                  :disabled="categories.length === 0"
                >
                  <!-- template 包裹循环 -->
                  <template v-for="(category, index) in categories">
                    <el-option
                      v-if="category.id != null"
                      :key="category.id || index"
                      :label="category.name"
                      :value="category.id"
                    />
                  </template>
                </el-select>
              </el-form-item>

              <el-form-item label="价格" prop="price">
                <el-input-number
                  v-model="productForm.price"
                  :min="0"
                  :precision="2"
                  :step="0.1"
                  placeholder="请输入商品价格"
                  style="width: 100%"
                />
                <span class="form-hint">单位：元</span>
              </el-form-item>

              <el-form-item label="原价" prop="originalPrice">
                <el-input-number
                  v-model="productForm.originalPrice"
                  :min="0"
                  :precision="2"
                  :step="0.1"
                  placeholder="请输入商品原价（可选）"
                  style="width: 100%"
                />
              </el-form-item>

              <el-form-item label="库存" prop="stock">
                <el-input-number
                  v-model="productForm.stock"
                  :min="0"
                  placeholder="请输入商品库存"
                  style="width: 100%"
                />
              </el-form-item>

              <el-form-item label="品牌" prop="brandId">
                <el-select
                  v-model="productForm.brandId"
                  filterable
                  placeholder="选择品牌"
                  style="width: 100%"
                  @change="onBrandSelect"
                >
                  <el-option
                    v-for="b in brandOptions"
                    :key="b.id"
                    :label="`${b.name} (${b.brandCode})`"
                    :value="b.id"
                  />
                </el-select>
                <div class="form-hint-inline">
                  在
                  <router-link to="/admin/brands">品牌管理</router-link>
                  中维护；未列出的名称可在下方补充（自动创建）
                </div>
                <el-input
                  v-model="productForm.brand"
                  placeholder="或输入新品牌名称（无下拉时）"
                  maxlength="50"
                  class="brand-fallback-input"
                  clearable
                />
              </el-form-item>
            </div>

            <div class="form-column">
              <el-form-item label="主图片" prop="mainImage">
                <div class="image-upload-container">
                  <el-image
                    v-if="productForm.mainImage"
                    :src="productForm.mainImage"
                    fit="cover"
                    class="image-upload-preview"
                  />
                  <div v-else class="image-upload-placeholder">
                    <el-icon :size="48"><Picture /></el-icon>
                    <p>点击上传主图片</p>
                  </div>
                  <input
                    type="file"
                    accept="image/*"
                    class="image-upload-input"
                    @change="handleImageUpload"
                  />
                </div>
              </el-form-item>

              <el-form-item label="商品图片" prop="images">
                <div class="form-images-upload">
                  <div class="images-grid">
                    <div
                      v-for="(image, index) in productForm.images"
                      :key="index"
                      class="image-item"
                    >
                      <el-image :src="image" fit="cover" class="image-preview" />
                      <div class="image-remove" @click="removeImage(index)">
                        <el-icon><Delete /></el-icon>
                      </div>
                    </div>
                    <div class="image-add-btn" @click="handleAddImage">
                      <el-icon><Plus /></el-icon>
                    </div>
                  </div>
                  <span class="form-hint">点击添加图片，最多上传9张</span>
                </div>
              </el-form-item>

              <el-form-item label="商品描述" prop="description">
                <el-input
                  v-model="productForm.description"
                  type="textarea"
                  :rows="5"
                  placeholder="请输入商品描述"
                  maxlength="500"
                  show-word-limit
                />
              </el-form-item>
            </div>
          </div>

          <el-form-item label="商品状态" prop="status">
            <el-radio-group v-model="productForm.status">
              <el-radio value="1">上架</el-radio>
              <el-radio value="0">下架</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">
          {{ isEdit ? "保存" : "添加" }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import {
  Search,
  Plus,
  Refresh,
  Delete,
  Box,
  User,
  Key,
  Picture,
} from "@element-plus/icons-vue";
import { useRouter } from "vue-router";
import AdminNavbar from "../component/AdminNavbar.vue";
import adminRequest from "@/admin/utils/request";
import { listBrandsEnabled, type BrandVo } from "@/admin/api/brand";

const router = useRouter();

// 定义商品接口
interface Product {
  id: number;
  name: string;
  spuCode: string;
  categoryName: string;
  price: number;
  originalPrice?: number;
  stock: number;
  spu: string;
  category: string;
  images: string[];
  description: string;
  createByName: string;
  status: "active" | "inactive" | "pending";
  image: string;
  mainImage: string;
  createdAt: string;
  brand: string;
  brandId?: number;
  createTime: string;
  updateTime: string;
}

// 定义商品表单接口
interface ProductForm {
  name: string;
  spuCode: string;
  categoryId: number | undefined;
  price: number;
  originalPrice?: number;
  stock: number;
  status: string;
  mainImage: string;
  images: string[];
  description: string;
  brand: string;
  brandId?: number;
}
interface Pagination {
  page: number;
  pageSize: number;
  total: number;
}

// State
const loading = ref(false);
const submitLoading = ref(false);
const searchKeyword = ref("");
const statusFilter = ref("");
const categoryFilter = ref("");
const descriptionFilter = ref("");
const createByFilter = ref("");
const idFilter = ref("");
const products = ref<Product[]>([]);
const total = ref(0);
const isEdit = ref(false);
const dialogVisible = ref(false);
const productFormRef = ref();
const currentEditProduct = ref<Product | null>(null);

// 分类列表
const categories = ref<Array<{ id: number; name: string }>>([]);
const brandOptions = ref<BrandVo[]>([]);

// 分页
const pagination = reactive<Pagination>({
  page: 1,
  pageSize: 10,
  total: 0,
});

// 表单
const productForm = reactive<ProductForm>({
  name: "",
  spuCode: "",
  categoryId: undefined,
  price: 0,
  originalPrice: undefined,
  stock: 0,
  status: "1",
  mainImage: "",
  images: [],
  description: "",
  brandId: undefined,
  brand: "",
});
// 表单验证规则
const productFormRules = {
  name: [
    { required: true, message: "请输入商品名称", trigger: "blur" },
    { min: 2, max: 100, message: "长度在 2 到 100 个字符", trigger: "blur" },
  ],
  spuCode: [{ required: true, message: "请输入商品SPU编码", trigger: "blur" }],
  categoryId: [{ required: true, message: "请选择商品分类", trigger: "change" }],
  price: [
    { required: true, message: "请输入商品价格", trigger: "blur" },
    { type: "number", message: "价格必须为数字", trigger: "blur" },
  ],
  stock: [
    { required: true, message: "请输入商品库存", trigger: "blur" },
    { type: "number", message: "库存必须为数字", trigger: "blur" },
  ],
  description: [
    { required: true, message: "请输入商品描述", trigger: "blur" },
    { min: 1, max: 500, message: "长度在 10 到 500 个字符", trigger: "blur" },
  ],
  brandId: [
    {
      validator: (_rule: unknown, _value: unknown, callback: (e?: Error) => void) => {
        if (productForm.brandId || productForm.brand?.trim()) {
          callback();
        } else {
          callback(new Error("请选择或输入品牌"));
        }
      },
      trigger: "change",
    },
  ],
};

// Methods

const fetchBrands = async () => {
  try {
    const data = await listBrandsEnabled();
    brandOptions.value = Array.isArray(data) ? data : [];
  } catch {
    ElMessage.warning("加载品牌列表失败");
  }
};

const onBrandSelect = (id: number) => {
  const b = brandOptions.value.find((x) => x.id === id);
  if (b) productForm.brand = b.name;
};

const resolveBrandId = (brandName?: string) => {
  if (!brandName) return undefined;
  return brandOptions.value.find((b) => b.name === brandName)?.id;
};

// 获取分类列表
const fetchCategories = async () => {
  try {
    const response = await adminRequest.get("/product/category", {
      params: {
        pageNum: 1,
        pageSize: 100, // 获取所有分类，假设最多100个
      },
    });
    // 处理分页响应，提取records数组
    let categoryRecords = [];
    // 响应拦截器已经将response.data转换为response.body
    const responseData = response.data || response;
    if (responseData && responseData.records) {
      categoryRecords = responseData.records;
    } else if (Array.isArray(responseData)) {
      categoryRecords = responseData;
    } else {
      categoryRecords = [];
    }
    // 过滤掉id为空或undefined的分类
    categories.value = categoryRecords.filter(
      (category: any) => category.id !== undefined && category.id !== null
    );
    console.log("获取到的分类列表:", JSON.parse(JSON.stringify(categories.value)));
    console.log("分类列表长度:", categories.value.length);
  } catch (error) {
    console.error("获取分类列表失败:", error);
    ElMessage.error("获取分类列表失败");
  }
};

// 获取商品列表
const fetchProducts = async () => {
  loading.value = true;
  try {
    // 准备请求参数
    const params: any = {
      pageNum: pagination.page,
      pageSize: pagination.pageSize,
    };

    // 添加搜索参数
    if (searchKeyword.value) {
      params.description = searchKeyword.value;
    }
    if (createByFilter.value) {
      params.createBy = createByFilter.value;
    }
    if (idFilter.value) {
      params.id = idFilter.value;
    }
    // 添加状态和分类筛选
    if (statusFilter.value) {
      params.status = statusFilter.value === "active" ? "1" : "0";
    }
    if (categoryFilter.value) {
      params.category = categoryFilter.value;
    }

    // 调用API接口
    const response = await adminRequest.get("/product/conditions-a", { params });

    // 处理响应数据
    const { records, total: totalCount } = response.data || response;

    // 转换状态格式
    const formattedProducts = records.map((product: any) => ({
      ...product,
      status: product.status === "1" ? "active" : "inactive",
      image: product.mainImage
        ? `${import.meta.env.VITE_IMG_BASE_URL}${product.mainImage}`
        : product.mainImage,
      createdAt: product.createTime,
      // 解析images字段
      images:
        typeof product.images === "string"
          ? JSON.parse(product.images).map(
              (img: string) => import.meta.env.VITE_IMG_BASE_URL + `${img}`
            )
          : product.images,
    }));

    products.value = formattedProducts;
    total.value = totalCount;
  } catch (error) {
    console.error("获取商品列表失败:", error);
    ElMessage.error("获取商品列表失败");
  } finally {
    loading.value = false;
  }
};

// 搜索
const handleSearch = () => {
  pagination.page = 1;
  fetchProducts();
};

// 刷新
const handleRefresh = () => {
  searchKeyword.value = "";
  statusFilter.value = "";
  categoryFilter.value = "";
  descriptionFilter.value = "";
  createByFilter.value = "";
  idFilter.value = "";
  pagination.page = 1;
  fetchProducts();
};

// 分页变化
const handleSizeChange = (size: number) => {
  pagination.pageSize = size;
  pagination.page = 1;
  fetchProducts();
};

const handlePageChange = (page: number) => {
  pagination.page = page;
  fetchProducts();
};

// 添加商品
const handleAddProduct = () => {
  isEdit.value = false;
  resetForm();
  dialogVisible.value = true;
};

// 编辑商品
const handleEdit = (product: Product) => {
  isEdit.value = true;
  Object.assign(productForm, {
    ...product,
    mainImage: product.image || product.mainImage || "",
    images: product.images || [],
    originalPrice: product.originalPrice || undefined,
    status: product.status === "active" ? "1" : "0",
    brand: product.brand || "",
    brandId: product.brandId ?? resolveBrandId(product.brand),
  });
  currentEditProduct.value = product;
  dialogVisible.value = true;
};

const handleManageSku = (product: Product) => {
  router.push({ path: "/admin/product-skus", query: { productId: String(product.id) } });
};

// 查看商品
const handleView = (product: Product) => {
  const baseUrl = (import.meta.env.BASE_URL || "/").replace(/\/$/, "");
  const detailUrl = `${baseUrl}/product/${product.id}`;
  const newTab = window.open(detailUrl, "_blank", "noopener,noreferrer");

  if (!newTab) {
    ElMessage.warning("浏览器拦截了新窗口，请允许弹窗后重试");
  }
};

// 删除商品
const handleDelete = (product: Product) => {
  ElMessageBox.confirm(`确定要删除商品 "${product.name}" 吗？`, "删除提示", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning",
  })
    .then(() => {
      // TODO: 实现删除逻辑
      products.value = products.value.filter((p) => p.id !== product.id);
      total.value = products.value.length;
      ElMessage.success("删除成功");
    })
    .catch(() => {
      // 取消删除
    });
};

// 切换商品状态
const handleToggleStatus = async (product: Product) => {
  const newStatus = product.status === "active" ? "inactive" : "active";
  const action = newStatus === "active" ? "上架" : "下架";
  const statusCode = newStatus === "active" ? "1" : "0";

  try {
    // 调用API接口
    const params = new URLSearchParams();
    params.append("id", product.id.toString());
    params.append("status", statusCode);

    await adminRequest.put(`/product/modify?${params}`, null, {
      headers: {
        "Content-Type": "application/x-www-form-urlencoded",
      },
    });

    // 更新本地状态
    product.status = newStatus;
    ElMessage.success(`商品已${action}`);
  } catch (error) {
    console.error("状态切换失败:", error);
    ElMessage.error(`商品${action}失败`);
  }
};

// 提交表单
const handleSubmit = async () => {
  if (!productFormRef.value) return;

  try {
    await productFormRef.value.validate();
    submitLoading.value = true;

    // 创建FormData对象
    const formData = new FormData();

    // 添加表单字段
    formData.append("name", productForm.name);
    formData.append("spuCode", productForm.spuCode);
    formData.append("description", productForm.description);
    formData.append("price", productForm.price.toString());
    if (productForm.originalPrice !== undefined) {
      formData.append("originalPrice", productForm.originalPrice.toString());
    }
    formData.append("stock", productForm.stock.toString());
    formData.append("categoryId", productForm.categoryId?.toString() || "");
    if (productForm.brandId) {
      formData.append("brandId", String(productForm.brandId));
    }
    if (productForm.brand) {
      formData.append("brand", productForm.brand);
    }
    formData.append("status", productForm.status);

    // 添加主图片，仅当图片为新上传的 base64 (data:) 时才传递文件
    if (productForm.mainImage && productForm.mainImage.startsWith("data:")) {
      const blob = await (await fetch(productForm.mainImage)).blob();
      formData.append("mainImage", blob, "main-image.jpg");
    }

    // 添加副图片
    for (let i = 0; i < productForm.images.length; i++) {
      const image = productForm.images[i];
      if (image && image.startsWith("data:")) {
        const blob = await (await fetch(image)).blob();
        formData.append("images", blob, `image-${i + 1}.jpg`);
      }
    }

    // 调用API接口
    if (isEdit.value) {
      // 追加商品ID
      formData.append("id", currentEditProduct.value?.id.toString() || "");

      const response = await adminRequest.put(`/product/modify`, formData, {
        headers: {
          "Content-Type": "multipart/form-data",
        },
      });
    } else {
      // 添加商品：使用POST请求，FormData
      const response = await adminRequest.post("/product/create", formData, {
        headers: {
          "Content-Type": "multipart/form-data",
        },
      });
    }

    ElMessage.success(isEdit.value ? "商品更新成功" : "商品添加成功");
    dialogVisible.value = false;
    fetchProducts();
  } catch (error) {
    console.error("表单提交失败:", error);
    ElMessage.error("表单提交失败");
  } finally {
    submitLoading.value = false;
  }
};

// 重置表单
const resetForm = () => {
  // 直接重置所有字段，确保完全清空
  productForm.name = "";
  productForm.spuCode = "";
  productForm.categoryId = undefined;
  productForm.price = 0;
  productForm.originalPrice = undefined;
  productForm.stock = 0;
  productForm.status = "1";
  productForm.mainImage = "";
  productForm.images = [];
  productForm.description = "";
  productForm.brandId = undefined;
  productForm.brand = "";

  // 重置表单验证状态
  if (productFormRef.value) {
    productFormRef.value.resetFields();
  }
};

// 添加图片
const handleAddImage = () => {
  if (productForm.images.length >= 9) {
    ElMessage.warning("最多只能上传9张图片");
    return;
  }

  const input = document.createElement("input");
  input.type = "file";
  input.accept = "image/*";
  input.multiple = true;

  input.addEventListener("change", (event) => {
    const target = event.target as HTMLInputElement;
    // 👇 增加空值判断
    if (!target.files || target.files.length === 0) return;

    const files = target.files;

    for (let i = 0; i < files.length; i++) {
      const file = files[i];
      if (!file) continue; // 👇 跳过空文件

      const reader = new FileReader();
      reader.onload = (e) => {
        const imageUrl = e.target?.result as string;
        if (imageUrl) productForm.images.push(imageUrl);
      };
      reader.readAsDataURL(file);
    }
  });

  input.click();
};

// 上传主图片
const handleImageUpload = async (event: Event) => {
  const target = event.target as HTMLInputElement;
  // 严格判断 files 和 file 是否存在
  if (!target.files || target.files.length === 0) return;

  const file = target.files[0];
  if (!file || !(file instanceof File)) return;

  try {
    // 读取文件内容为base64
    const reader = new FileReader();
    reader.onload = (e) => {
      const imageUrl = e.target?.result as string;
      productForm.mainImage = imageUrl;
    };
    reader.readAsDataURL(file);

    // ElMessage.success('主图片上传成功');
  } catch (error) {
    console.error("主图片上传失败:", error);
    ElMessage.error("主图片上传失败");
  } finally {
    if (target) {
      target.value = "";
    }
  }
};

// 删除图片
const removeImage = (index: number) => {
  productForm.images.splice(index, 1);
};

// 获取状态文本
const getStatusText = (status: string) => {
  const statusMap: Record<string, string> = {
    active: "上架",
    inactive: "下架",
    pending: "审核中",
  };
  return statusMap[status] || status;
};

// 获取状态类型
const getStatusType = (status: string) => {
  const typeMap: Record<string, "danger" | "primary" | "success" | "warning" | "info"> = {
    active: "success",
    inactive: "danger",
    pending: "warning",
  };
  const type = typeMap[status];
  return type || "info";
};

// 获取状态标签类型
const getStatusTagType = (status: string) => {
  const typeMap: Record<string, "danger" | "primary" | "success" | "warning" | "info"> = {
    active: "success",
    inactive: "danger",
    pending: "warning",
  };
  const type = typeMap[status];
  return type || "info";
};

// Lifecycle
onMounted(() => {
  fetchProducts();
  fetchCategories();
  fetchBrands();
});
</script>

<style lang="scss">
@import "../styles/products.scss";

.form-hint-inline {
  font-size: 12px;
  color: #909399;
  margin-top: 6px;
  line-height: 1.5;
}
.brand-fallback-input {
  margin-top: 8px;
}
</style>
