<template>
  <div class="merchant-products">
    <!-- Header -->
    <div class="dashboard-header">
      <div class="header-left">
        <div class="logo">Merchant Dashboard</div>
        <div class="breadcrumb">Home / Products</div>
      </div>
      <!-- <div class="header-right">
        <div class="user-info">
          <div class="user-avatar">M</div>
          <div class="user-name">Merchant</div>
        </div>
      </div> -->
      <div class="header-right">
        <el-dropdown>
          <!-- 触发区域 -->
          <div class="user-info" style="cursor: pointer; outline: none">
            <div class="user-avatar">M</div>
            <div class="user-name">Merchant</div>
            <el-icon style="margin-left: 4px"><ArrowDown /></el-icon>
          </div>

          <!-- 下拉菜单 -->
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item @click="handleLogout">
                <el-icon><SwitchButton /></el-icon>
                <span style="margin-left: 6px">退出登录</span>
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>

    <!-- Main Content Area -->
    <div class="dashboard-content">
      <!-- Sidebar Component -->
      <Sidebar :active-menu="activeMenu" @menu-click="handleMenuClick" />

      <!-- Main Content -->
      <div class="dashboard-main">
        <!-- 页面标题 -->
        <div class="products-header">
          <h1 class="header-title">Product Management</h1>
          <p class="header-subtitle">Manage your products, add new items, and update existing ones</p>
        </div>

        <!-- 工具栏 -->
        <div class="products-toolbar">
          <!-- <div class="toolbar-left">
            <el-input
              v-model="searchKeyword"
              placeholder="Search product name..."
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

            <el-select
              v-model="statusFilter"
              placeholder="Product Status"
              clearable
              class="status-select"
              style="width: 140px"
              size="default"
              @change="handleSearch"
            >
              <el-option label="All" value="" />
              <el-option label="Active" value="1" />
              <el-option label="Inactive" value="0" />
            </el-select>
          </div> -->

          <div class="toolbar-right">
            <el-button type="info" :icon="Refresh" @click="handleRefresh" :loading="loading">
              Refresh
            </el-button>
            <el-button type="primary" :icon="Plus" @click="handleAddProduct">
              Add Product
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
          >
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column label="Product Image" width="100" class-name="product-image-cell">
              <template #default="{ row }">
                <el-image
                  :src="row.image"
                  :preview-src-list="[row.image]"
                  fit="cover"
                  class="product-image"
                />
              </template>
            </el-table-column>
            <el-table-column
              prop="name"
              label="Product Name"
              min-width="180"
              class-name="product-name-cell"
            />
            <el-table-column prop="category" label="Category" width="120" />
            <el-table-column
              prop="price"
              label="Price"
              width="120"
              class-name="product-price-cell"
            >
              <template #default="{ row }">
                <span class="price-text">￥{{ row.price }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="stock" label="Stock" width="80" />
            <el-table-column prop="sales" label="Sales" width="100" />
            <el-table-column prop="status" label="Status" width="100">
              <template #default="{ row }">
                <el-tag
                  :type="row.status === '1' ? 'success' : 'info'"
                  effect="plain"
                  class="status-badge"
                >
                  {{ row.status === '1' ? 'Active' : 'Inactive' }}
                </el-tag>
              </template>
            </el-table-column>

            <el-table-column fixed="right" class-name="product-actions-cell" width="220">
              <template #default="{ row }">
                <el-button type="primary" size="small" @click="handleEdit(row)">
                  Edit
                </el-button>
                <el-button
                  :type="row.status === '1' ? 'warning' : 'success'"
                  size="small"
                  @click="handleToggleStatus(row)"
                >
                  {{ row.status === '1' ? 'Disable' : 'Enable' }}
                </el-button>
                <!-- <el-button type="danger" size="small" @click="handleDelete(row)">
                  Delete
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
            <h3 class="empty-title">No products yet</h3>
            <p class="empty-desc">Click "Add Product" button to add your first product</p>
            <el-button type="primary" @click="handleAddProduct"> Add Product </el-button>
          </div>

          <!-- 分页 -->
          <div class="table-footer">
            <div class="total-info">
              Total <span class="total-count">{{ total }}</span> products
            </div>
            <el-pagination
              v-model:current-page="pagination.page"
              v-model:page-size="pagination.pageSize"
              :total="total"
              :page-sizes="[10, 20, 50]"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="handleSizeChange"
              @current-change="handlePageChange"
            />
          </div>
        </div>

        <!-- 添加/编辑商品弹窗 -->
        <el-dialog
          v-model="dialogVisible"
          :title="isEdit ? 'Edit Product' : 'Add Product'"
          width="700px"
          class="add-product-modal"
          :close-on-click-modal="false"
          @close="resetForm"
        >
          <el-form
            ref="productFormRef"
            :model="productForm"
            :rules="formRules"
            label-width="120px"
            class="product-form"
          >
            <el-form-item label="Product Name" prop="name">
              <el-input v-model="productForm.name" placeholder="Enter product name" />
            </el-form-item>

            <el-form-item label="SPU Code" prop="spuCode">
              <el-input v-model="productForm.spuCode" placeholder="Enter SPU code" />
            </el-form-item>

            <el-form-item label="Category" prop="categoryId">
              <el-cascader
                v-model="productForm.categoryId"
                :options="categoryList"
                :props="{ value: 'id', label: 'name', children: 'children', emitPath: false, checkStrictly: true }"
                placeholder="Select category"
                style="width: 100%"
                clearable
              />
            </el-form-item>

            <el-form-item label="Brand" prop="brand">
              <el-input v-model="productForm.brand" placeholder="Enter brand name" />
            </el-form-item>

            <el-row :gutter="20">
              <el-col :span="8">
                <el-form-item label="Price" prop="price">
                  <el-input-number v-model="productForm.price" :min="0" :precision="2" controls-position="right" style="width: 100%" />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="Orig. Price" prop="originalPrice">
                  <el-input-number v-model="productForm.originalPrice" :min="0" :precision="2" controls-position="right" style="width: 100%" />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="Stock" prop="stock">
                  <el-input-number v-model="productForm.stock" :min="0" controls-position="right" style="width: 100%" />
                </el-form-item>
              </el-col>
            </el-row>

            <el-form-item label="Main Image" prop="mainImage">
               <div style="display: flex; gap: 10px; align-items: center;">
                <input type="file" accept="image/*" @change="handleMainImageChange" style="display: none;" ref="mainImageInput" />
                <el-button @click="triggerMainImageInput">Select Main Image</el-button>
                <div v-if="productForm.mainImagePreview" style="margin-left: 10px;">
                  <el-image :src="productForm.mainImagePreview" style="height: 60px; width: 60px" fit="cover" />
                </div>
               </div>
            </el-form-item>

            <el-form-item label="Sub Images" prop="images">
               <div style="display: flex; flex-direction: column; gap: 10px;">
                <div style="display: flex; gap: 10px; align-items: center;">
                  <input type="file" accept="image/*" multiple @change="handleImagesChange" style="display: none;" ref="imagesInput" />
                  <el-button @click="triggerImagesInput">Select Sub Images</el-button>
                  <span>{{ productForm.imagesPreviews.length }} images selected</span>
                </div>
                <div v-if="productForm.imagesPreviews.length > 0" style="display: flex; gap: 10px; flex-wrap: wrap;">
                  <div v-for="(preview, idx) in productForm.imagesPreviews" :key="idx" style="position: relative;">
                    <el-image :src="preview" style="height: 60px; width: 60px" fit="cover" />
                    <el-button type="danger" size="small" circle style="position: absolute; top: -5px; right: -5px; padding: 4px;" @click="removeSubImage(idx)">X</el-button>
                  </div>
                </div>
               </div>
            </el-form-item>

            <el-form-item label="Description" prop="description">
              <el-input
                v-model="productForm.description"
                type="textarea"
                :rows="4"
                placeholder="Enter product description"
              />
            </el-form-item>

            <el-form-item label="Status" prop="status">
              <el-switch
                v-model="productForm.status"
                active-value="1"
                inactive-value="0"
                active-text="Active"
                inactive-text="Inactive"
              />
            </el-form-item>
          </el-form>
          <template #footer>
            <el-button @click="dialogVisible = false">Cancel</el-button>
            <el-button type="primary" @click="handleSubmit" :loading="submitting">
              {{ isEdit ? 'Update' : 'Add' }} Product
            </el-button>
          </template>
        </el-dialog>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { 
  Search, 
  Refresh, 
  Plus, 
  Box 
} from '@element-plus/icons-vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import Sidebar from '../component/Sidebar.vue';
import type { FormInstance, FormRules } from 'element-plus';
import merchantRequest from '../../../utils/merchantRequest';
import { useMerchantInfoStore } from '@/stores/merchant';

const router = useRouter();

// Active menu state
const activeMenu = ref('products');
const merchantStore = useMerchantInfoStore();

// Handle menu click
const handleMenuClick = (menu: string) => {
  const routes: Record<string, string> = {
    dashboard: '/merchant/dashboard',
    products: '/merchant/products',
    orders: '/merchant/orders',
    customers: '/merchant/customers',
    analytics: '/merchant/analytics',
    settings: '/merchant/settings'
  };
  if (routes[menu]) {
    router.push(routes[menu]);
  }
};

// Loading state
const loading = ref(false);
const submitting = ref(false);

// Search and filters
const searchKeyword = ref('');
const statusFilter = ref('');

interface ProductRecord {
  id: number;
  name: string;
  spuCode: string;
  description: string;
  price: number;
  originalPrice: number;
  stock: number;
  categoryName: string;
  brand: string;
  mainImage: string;
  images: string;
  status: string;
  createByName: string;
  createTime: string;
  updateTime: string;
}

interface ProductPageBody {
  records: ProductRecord[];
  total: number;
  size: number;
  current: number;
  pages: number;
}

interface ProductListResponse {
  headers: Record<string, unknown>;
  body: ProductPageBody;
  statusCode: string;
  statusCodeValue: number;
}

interface ProductQueryParams {
  productId?: number;
  keyword?: string;
  name?: string;
  status?: string | number;
  joinStartTime?: string;
  joinEndTime?: string;
  pageNum: number;
  pageSize: number;
}

interface TableProduct {
  id: number;
  name: string;
  spuCode: string;
  categoryId: string;
  description: string;
  originalPrice: number;
  brand: string;
  category: string;
  price: number;
  stock: number;
  sales: number;
  image: string;
  status: string;
}

// Dialog state
const dialogVisible = ref(false);
const isEdit = ref(false);
const productFormRef = ref<FormInstance>();
const categoryList = ref<any[]>([]);

const mainImageInput = ref<HTMLInputElement | null>(null);
const imagesInput = ref<HTMLInputElement | null>(null);

const triggerMainImageInput = () => {
  mainImageInput.value?.click();
};

const triggerImagesInput = () => {
  imagesInput.value?.click();
};

const fetchCategories = async () => {
  try {
    const res = await merchantRequest.get('/product/tree-category', {
      params: { pageNum: 1, pageSize: 100 }
    }) as any;
    if (res && res.body && res.body.records) {
      categoryList.value = res.body.records;
    }
  } catch (error) {
    console.error('Failed to fetch categories:', error);
  }
};

// Form data
const productForm = reactive({
  id: null as number | null,
  name: '',
  spuCode: '',
  categoryId: null as any,
  brand: '',
  price: 0,
  originalPrice: 0,
  stock: 0,
  description: '',
  status: '1',
  mainImageFile: null as any,
  mainImagePreview: '',
  imagesFiles: [] as any[],
  imagesPreviews: [] as string[],
});

// Image handlers
const handleMainImageChange = (e: Event) => {
  const target = e.target as HTMLInputElement;
  if (target.files && target.files.length > 0) {
    const file = target.files[0] as File;
    if (productForm.mainImagePreview && productForm.mainImagePreview.startsWith('blob:')) {
      URL.revokeObjectURL(productForm.mainImagePreview);
    }
    productForm.mainImageFile = file;
    productForm.mainImagePreview = URL.createObjectURL(file);
  }
  if (target) {
    target.value = '';
  }
};

const handleImagesChange = (e: Event) => {
  const target = e.target as HTMLInputElement;
  if (target.files && target.files.length > 0) {
    for (let i = 0; i < target.files.length; i++) {
      const file = target.files[i] as File;
      productForm.imagesFiles.push(file);
      productForm.imagesPreviews.push(URL.createObjectURL(file));
    }
  }
  // reset input value so same files re-trigger change event if needed
  if (target) {
    target.value = '';
  }
};

const removeSubImage = (index: number) => {
  productForm.imagesFiles.splice(index, 1);
  productForm.imagesPreviews.splice(index, 1);
};

// Form validation rules
const formRules: FormRules = {
  name: [{ required: true, message: 'Please enter product name', trigger: 'blur' }],
  categoryId: [{ required: true, message: 'Please select category', trigger: 'change' }],
  price: [{ required: true, message: 'Please enter price', trigger: 'blur' }],
  stock: [{ required: true, message: 'Please enter stock', trigger: 'blur' }]
};

// Pagination
const pagination = reactive({
  page: 1,
  pageSize: 10
});

const products = ref<TableProduct[]>([]);
const total = ref(0);

const mapProductToTable = (item: ProductRecord): TableProduct => {
  const imgBase = import.meta.env ? import.meta.env.VITE_IMG_BASE_URL : '';
  const mainImage = item.mainImage || '';
  const fullImage = mainImage.startsWith('http') ? mainImage : `${imgBase}${mainImage}`;

  return {
    id: item.id,
    name: item.name || '',
    spuCode: item.spuCode || '',
    categoryId: (item as any).categoryId || '',
    description: item.description || '',
    originalPrice: Number(item.originalPrice || 0),
    brand: item.brand || '',
    category: item.categoryName || '-',
    price: Number(item.price || 0),
    stock: Number(item.stock || 0),
    sales: 0,
    image: fullImage,
    status: item.status === '1' ? '1' : '0'
  };
};

const fetchProducts = async () => {
  loading.value = true;
  try {
    const params: ProductQueryParams = {
      pageNum: pagination.page,
      pageSize: pagination.pageSize
    };

    if (searchKeyword.value.trim()) {
      const keyword = searchKeyword.value.trim();
      params.keyword = keyword;
      params.name = keyword;
    }

    if (statusFilter.value !== '') {
      params.status = statusFilter.value;
    }

    const response = await merchantRequest.get<ProductListResponse>('/merchant/products', {
      params
    }) as unknown as ProductListResponse;

    const pageData = response.body;
    products.value = Array.isArray(pageData.records)
      ? pageData.records.map(mapProductToTable)
      : [];
    total.value = pageData.total || 0;
    pagination.page = pageData.current || pagination.page;
    pagination.pageSize = pageData.size || pagination.pageSize;
  } catch (error) {
    console.error('获取商品列表失败:', error);
    products.value = [];
    total.value = 0;
    ElMessage.error('获取商品列表失败');
  } finally {
    loading.value = false;
  }
};

// Search handler
const handleSearch = () => {
  pagination.page = 1;
  fetchProducts();
};

// Refresh handler
const handleRefresh = () => {
  searchKeyword.value = '';
  statusFilter.value = '';
  pagination.page = 1;
  fetchProducts();
};

// Add product handler
const handleAddProduct = () => {
  isEdit.value = false;
  resetForm();
  dialogVisible.value = true;
};

const handleLogout = async () => {
  console.log("Logout clicked");
  try {
    const response = await merchantRequest.post("/auth/logout") as unknown as any;
    console.log("Logout response:", response);
    if (response && response.statusCodeValue === 200) {
      // Clear any stored user info or tokens here if needed
      merchantStore.removeMerchantInfo();

      ElMessage.success("Logout successful");
      router.push("/merchant/login");
    } else {
      ElMessage.error("Logout failed");
    }
  } catch (error) {
    console.error("Logout error:", error);
    ElMessage.error("Logout failed");
  }
};

// Edit product handler
const handleEdit = async (row: any) => {
  isEdit.value = true;
  try {
    const res = await merchantRequest.get('/merchant/product/detail', {
      params: { productId: row.id }
    }) as any;
    
    if (res && res.body) {
      const detail = res.body;
      let cid = detail.categoryId;
      // Ensure categoryId is a Number to match cascader nodes strictly
      if (cid !== null && cid !== undefined) {
        cid = Number(cid);
      }
      
      const imgBase = import.meta.env ? import.meta.env.VITE_IMG_BASE_URL : '';
      const mainImage = detail.mainImage || '';
      const fullImage = mainImage.startsWith('http') ? mainImage : (mainImage ? `${imgBase}${mainImage}` : '');
      
      // Parse sub-images
      let parsedImagesPreviews: string[] = [];
      if (detail.images) {
        let imgArray: string[] = [];
        if (Array.isArray(detail.images)) {
          imgArray = detail.images.filter((img: any) => typeof img === 'string' && img.trim() !== '');
        } else if (typeof detail.images === 'string') {
          imgArray = detail.images.split(',').filter((img: string) => img.trim() !== '');
        }
        parsedImagesPreviews = imgArray.map((img: string) => img.startsWith('http') ? img : `${imgBase}${img}`);
      }

      Object.assign(productForm, {
        id: detail.id,
        name: detail.name || '',
        spuCode: detail.spuCode || '',
        categoryId: cid || null,
        brand: detail.brand || '',
        price: detail.price || 0,
        originalPrice: detail.originalPrice || 0,
        stock: detail.stock || 0,
        description: detail.description || '',
        status: detail.status !== undefined ? String(detail.status) : '1',
        mainImagePreview: fullImage || '',
        mainImageFile: null,
        imagesFiles: [],
        imagesPreviews: parsedImagesPreviews
      });
      dialogVisible.value = true;
    } else {
      ElMessage.error('获取商品详情失败');
    }
  } catch (error) {
    console.error('Failed to fetch product details:', error);
    ElMessage.error('获取商品详情异常');
  }
};

// Toggle status handler
const handleToggleStatus = async (row: any) => {
  const newStatus = row.status === '1' ? '0' : '1';
  try {
    const params = {
      id: row.id,
      status: newStatus
    };
    await merchantRequest.put('/product/modify', null, { params });
    const product = products.value.find(p => p.id === row.id);
    if (product) {
      product.status = newStatus;
      ElMessage.success(`Product ${newStatus === '1' ? 'enabled' : 'disabled'} successfully`);
    }
  } catch (error) {
    console.error('Failed to toggle status:', error);
    ElMessage.error('Failed to change product status');
  }
};

// Delete handler
const handleDelete = (row: any) => {
  ElMessageBox.confirm(
    'Are you sure you want to delete this product?',
    'Warning',
    {
      confirmButtonText: 'OK',
      cancelButtonText: 'Cancel',
      type: 'warning'
    }
  ).then(() => {
    const index = products.value.findIndex(p => p.id === row.id);
    if (index !== -1) {
      products.value.splice(index, 1);
      total.value = products.value.length;
      ElMessage.success('Product deleted successfully');
    }
  }).catch(() => {
    // User cancelled
  });
};

// Form submission
const handleSubmit = async () => {
  if (!productFormRef.value) return;
  
  await productFormRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true;
      try {
        const formData = new FormData();
        formData.append('name', productForm.name);
        formData.append('spuCode', productForm.spuCode);
        formData.append('description', productForm.description);
        formData.append('price', String(productForm.price));
        formData.append('originalPrice', String(productForm.originalPrice));
        formData.append('stock', String(productForm.stock));
        formData.append('brand', productForm.brand);
        formData.append('status', productForm.status);
        
        let cid = productForm.categoryId;
        if (Array.isArray(cid)) {
          cid = cid[cid.length - 1]; // cascader gives path, use leaf node
        }
        if (cid) formData.append('categoryId', String(cid));

        if (productForm.mainImageFile) {
          formData.append('mainImage', productForm.mainImageFile);
        }

        productForm.imagesFiles.forEach((file) => {
          formData.append('images', file);
        });

        if (isEdit.value && productForm.id !== null) {
          // Edit product
          formData.append('id', productForm.id.toString());

          await merchantRequest.put('/product/modify', formData, {
            headers: { 'Content-Type': 'multipart/form-data' }
          });
          ElMessage.success('Product updated successfully');
          fetchProducts(); // Refresh list after edit
        } else {
          // Create product
          await merchantRequest.post('/product/create', formData, {
            headers: { 'Content-Type': 'multipart/form-data' }
          });
          ElMessage.success('Product added successfully');
          pagination.page = 1;
          fetchProducts();
        }
        
        dialogVisible.value = false;
      } catch (error) {
        console.error('Save failed:', error);
        ElMessage.error('Product save failed');
      } finally {
        submitting.value = false;
      }
    }
  });
};

// Reset form
const resetForm = () => {
  Object.assign(productForm, {
    id: null,
    name: '',
    spuCode: '',
    categoryId: null,
    brand: '',
    price: 0,
    originalPrice: 0,
    stock: 0,
    description: '',
    status: '1',
    mainImageFile: null,
    mainImagePreview: '',
    imagesFiles: [],
    imagesPreviews: []
  });
  if (productFormRef.value) {
    productFormRef.value.resetFields();
  }
};

// Pagination handlers
const handleSizeChange = (val: number) => {
  pagination.pageSize = val;
  pagination.page = 1;
  fetchProducts();
};

const handlePageChange = (val: number) => {
  pagination.page = val;
  fetchProducts();
};

onMounted(() => {
  fetchProducts();
  fetchCategories();
});
</script>

<style scoped lang="scss">
@import '../styles/Products.scss';
</style>
