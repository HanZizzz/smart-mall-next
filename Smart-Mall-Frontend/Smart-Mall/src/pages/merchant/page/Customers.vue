<template>
  <div class="merchant-customers">
    <!-- Header -->
    <div class="dashboard-header">
      <div class="header-left">
        <div class="logo">Merchant Dashboard</div>
        <div class="breadcrumb">Home / Customers</div>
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
      <Sidebar :active-menu="activeMenu" @menu-click="setActiveMenu" />

      <!-- Main Content -->
      <div class="dashboard-main">
        <!-- Page Header -->
        <div class="customers-header">
          <h1 class="header-title">Customer Management</h1>
          <p class="header-subtitle">Manage and view your customer information</p>
        </div>

        <!-- Toolbar Section -->
        <div class="customers-toolbar">
          <div class="toolbar-left">
            <el-input
              v-model="searchQuery"
              placeholder="Search by name or email..."
              class="search-input"
              clearable
              @input="handleSearch"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
            <el-select
              v-model="statusFilter"
              placeholder="Filter by status"
              clearable
              @change="handleFilter"
            >
              <el-option label="All Customers" value="" />
              <el-option label="Active" value="1" />
              <el-option label="Inactive" value="0" />
            </el-select>
            <el-date-picker
              v-model="dateRange"
              type="daterange"
              range-separator="To"
              start-placeholder="Start Date"
              end-placeholder="End Date"
              clearable
              @change="handleDateFilter"
            />
          </div>
          <div class="toolbar-right">
            <el-button type="primary" :icon="Refresh" @click="handleRefresh">
              Refresh
            </el-button>
            <el-button :icon="Download" @click="handleExport">
              Export
            </el-button>
          </div>
        </div>

        <!-- Customers Table -->
        <div class="customers-table">
          <el-table :data="customers" :loading="loading" style="width: 100%" stripe>
            <el-table-column prop="id" label="Customer ID" width="140" />
            <el-table-column label="Customer" width="220">
              <template #default="scope">
                <div class="customer-info">
                  <el-avatar :size="40" :src="scope.row.avatar">
                    {{ scope.row.name?.charAt(0)?.toUpperCase() || 'U' }}
                  </el-avatar>
                  <div class="customer-details">
                    <div class="customer-name">{{ scope.row.name }}</div>
                    <div class="customer-email">{{ scope.row.email }}</div>
                  </div>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="phone" label="Phone" width="140" />
            <el-table-column prop="totalOrders" label="Total Orders" width="120">
              <template #default="scope">
                <span class="orders-count">{{ scope.row.totalOrders }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="totalSpent" label="Total Spent" width="140">
              <template #default="scope">
                <span class="amount-text">￥{{ scope.row.totalSpent.toFixed(2) }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="Status" width="120">
              <template #default="scope">
                <el-tag
                  :type="getStatusTagType(scope.row.status)"
                  effect="light"
                  size="small"
                >
                  {{ getStatusText(scope.row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="joinDate" label="Join Date" width="140" />
            <el-table-column label="Actions" width="160" fixed="right" class-name="customer-actions-cell">
              <template #default="scope">
                <el-button type="primary" size="small" link @click="handleViewDetail(scope.row)">
                  View
                </el-button>
                <el-button type="info" size="small" link @click="handleEdit(scope.row)">
                  Edit
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <div class="table-footer">
            <div class="total-info">
              Showing <span class="total-count">{{ customers.length }}</span> of {{ totalCustomers }} customers
            </div>
            <el-pagination
              v-model:current-page="currentPage"
              v-model:page-size="pageSize"
              :page-sizes="[10, 20, 50, 100]"
              :total="totalCustomers"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
            />
          </div>
        </div>

        <!-- Empty State -->
        <div v-if="!loading && customers.length === 0" class="empty-state">
          <el-icon class="empty-icon" :size="80">
            <User />
          </el-icon>
          <h3 class="empty-title">No customers found</h3>
          <p class="empty-desc">Try adjusting your search or filter criteria</p>
          <el-button type="primary" @click="handleRefresh">
            Refresh List
          </el-button>
        </div>

        <!-- Customer Detail Modal -->
        <el-dialog
          v-model="detailDialogVisible"
          title="Customer Details"
          width="700px"
          class="customer-detail-modal"
        >
          <div v-if="selectedCustomer" class="customer-detail">
            <!-- Customer Info Overview -->
            <div class="customer-overview">
              <div class="customer-card">
                <div class="customer-header">
                  <el-avatar :size="80" :src="selectedCustomer.avatar">
                    {{ selectedCustomer.name?.charAt(0)?.toUpperCase() || 'U' }}
                  </el-avatar>
                  <div class="customer-basic">
                    <h3 class="customer-name">{{ selectedCustomer.name }}</h3>
                    <el-tag :type="getStatusTagType(selectedCustomer.status)" effect="light">
                      {{ getStatusText(selectedCustomer.status) }}
                    </el-tag>
                  </div>
                </div>
              </div>
            </div>

            <!-- Contact Information -->
            <div class="contact-section">
              <h4 class="section-title">Contact Information</h4>
              <div class="info-grid">
                <div class="info-item">
                  <span class="info-label">Email</span>
                  <span class="info-value">{{ selectedCustomer.email }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">Phone</span>
                  <span class="info-value">{{ selectedCustomer.phone }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">Join Date</span>
                  <span class="info-value">{{ selectedCustomer.joinDate }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">Customer ID</span>
                  <span class="info-value">{{ selectedCustomer.id }}</span>
                </div>
              </div>
            </div>

            <!-- Address Information -->
            <div class="address-section">
              <h4 class="section-title">Shipping Address</h4>
              <div class="address-card">
                <div class="info-row">
                  <span class="info-label">Name:</span>
                  <span class="info-value">{{ selectedCustomer.address.name || '-' }}</span>
                </div>
                <div class="info-row">
                  <span class="info-label">Phone:</span>
                  <span class="info-value">{{ selectedCustomer.address.phone || '-' }}</span>
                </div>
                <div class="info-row">
                  <span class="info-label">Address:</span>
                  <span class="info-value address">{{ selectedCustomer.address.street || '-' }}, {{ selectedCustomer.address.city || '-' }}, {{ selectedCustomer.address.state || '-' }} {{ selectedCustomer.address.zipCode || '-' }}</span>
                </div>
              </div>
            </div>

            <!-- Order Statistics -->
            <div class="stats-section">
              <h4 class="section-title">Order Statistics</h4>
              <div class="stats-grid">
                <div class="stat-item">
                  <div class="stat-label">Total Orders</div>
                  <div class="stat-value">{{ selectedCustomer.totalOrders }}</div>
                </div>
                <div class="stat-item">
                  <div class="stat-label">Total Spent</div>
                  <div class="stat-value amount">${{ selectedCustomer.totalSpent.toFixed(2) }}</div>
                </div>
                <div class="stat-item">
                  <div class="stat-label">Average Order</div>
                  <div class="stat-value">${{ selectedCustomer.totalOrders > 0 ? (selectedCustomer.totalSpent / selectedCustomer.totalOrders).toFixed(2) : '0.00' }}</div>
                </div>
                <div class="stat-item">
                  <div class="stat-label">Last Order</div>
                  <div class="stat-value">{{ selectedCustomer.lastOrderDate }}</div>
                </div>
              </div>
            </div>
          </div>

          <template #footer>
            <el-button @click="detailDialogVisible = false">Close</el-button>
            <el-button type="primary" @click="handleEdit(selectedCustomer)">Edit Customer</el-button>
          </template>
        </el-dialog>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { 
  Search, 
  Refresh, 
  Download, 
  User 
} from '@element-plus/icons-vue';
import { ElMessage } from 'element-plus';
import Sidebar from '../component/Sidebar.vue';
import merchantRequest from '../../../utils/merchantRequest';
import { useMerchantInfoStore } from '@/stores/merchant';

const router = useRouter();
const route = useRoute();
const merchantStore = useMerchantInfoStore();

// Active menu state
const activeMenu = ref('customers');

// Set active menu and navigate
const setActiveMenu = (menu: string) => {
  activeMenu.value = menu;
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

// Search and filter states
const searchQuery = ref('');
const statusFilter = ref<string>('');
const dateRange = ref<[Date, Date] | null>(null);
const loading = ref(false);

// Pagination
const currentPage = ref(1);
const pageSize = ref(10);
const totalCustomers = ref(0);

// Modal states
const detailDialogVisible = ref(false);
const selectedCustomer = ref<any>(null);

interface CustomerApiRecord {
  userId: number;
  customerId: string;
  customerName: string;
  email: string;
  phone: string;
  totalOrders: number;
  totalSpent: number;
  status: number;
  joinDate: string | null;
}

interface CustomerPageBody {
  records: CustomerApiRecord[];
  total: number;
  size: number;
  current: number;
  pages: number;
}

interface CustomerListResponse {
  headers: Record<string, unknown>;
  body: CustomerPageBody;
  statusCode: string;
  statusCodeValue: number;
}

interface CustomerItem {
  id: string;
  name: string;
  email: string;
  phone: string;
  avatar: string;
  totalOrders: number;
  totalSpent: number;
  status: number;
  joinDate: string;
  lastOrderDate: string;
  address: {
    name: string;
    phone: string;
    street: string;
    city: string;
    state: string;
    zipCode: string;
  };
}

interface CustomerQueryParams {
  productId?: number;
  keyword?: string;
  status?: number;
  joinStartTime?: string;
  joinEndTime?: string;
  pageNum: number;
  pageSize: number;
}

const customers = ref<CustomerItem[]>([]);

const formatDateTime = (value: Date): string => {
  const year = value.getFullYear();
  const month = String(value.getMonth() + 1).padStart(2, '0');
  const day = String(value.getDate()).padStart(2, '0');
  const hour = String(value.getHours()).padStart(2, '0');
  const minute = String(value.getMinutes()).padStart(2, '0');
  const second = String(value.getSeconds()).padStart(2, '0');
  return `${year}-${month}-${day} ${hour}:${minute}:${second}`;
};

const mapCustomer = (record: CustomerApiRecord): CustomerItem => {
  return {
    id: record.customerId || `CUST-${record.userId}`,
    name: record.customerName || '-',
    email: record.email || '-',
    phone: record.phone || '-',
    avatar: '',
    totalOrders: record.totalOrders || 0,
    totalSpent: Number(record.totalSpent || 0),
    status: record.status ?? 0,
    joinDate: record.joinDate || '-',
    lastOrderDate: '-',
    address: {
      name: '',
      phone: '',
      street: '',
      city: '',
      state: '',
      zipCode: ''
    }
  };
};

const fetchCustomers = async () => {
  loading.value = true;
  try {
    const params: CustomerQueryParams = {
      pageNum: currentPage.value,
      pageSize: pageSize.value
    };

    const queryProductId = route.query.productId;
    if (typeof queryProductId === 'string' && queryProductId.trim() !== '') {
      const productId = Number(queryProductId);
      if (!Number.isNaN(productId)) {
        params.productId = productId;
      }
    }

    if (searchQuery.value.trim()) {
      params.keyword = searchQuery.value.trim();
    }

    if (statusFilter.value !== '') {
      params.status = Number(statusFilter.value);
    }

    if (dateRange.value?.length === 2) {
      params.joinStartTime = formatDateTime(dateRange.value[0]);
      params.joinEndTime = formatDateTime(dateRange.value[1]);
    }

    const response = await merchantRequest.get<CustomerListResponse>('/merchant/product/customers', {
      params
    }) as unknown as CustomerListResponse;

    const pageBody = response.body;
    customers.value = Array.isArray(pageBody.records)
      ? pageBody.records.map(mapCustomer)
      : [];
    totalCustomers.value = pageBody.total || 0;
    currentPage.value = pageBody.current || currentPage.value;
    pageSize.value = pageBody.size || pageSize.value;
  } catch (error) {
    console.error('获取客户列表失败:', error);
    customers.value = [];
    totalCustomers.value = 0;
    ElMessage.error('获取客户列表失败');
  } finally {
    loading.value = false;
  }
};

// Get status tag type
const getStatusTagType = (status: number) => {
  const typeMap: Record<number, 'success' | 'info'> = {
    1: 'success',
    0: 'info'
  };
  return typeMap[status] || 'info';
};

const getStatusText = (status: number) => {
  return status === 1 ? 'Active' : 'Inactive';
};

// Handle search
const handleSearch = () => {
  currentPage.value = 1;
  fetchCustomers();
};

// Handle filter
const handleFilter = () => {
  currentPage.value = 1;
  fetchCustomers();
};

// Handle date filter
const handleDateFilter = () => {
  currentPage.value = 1;
  fetchCustomers();
};

// Handle refresh
const handleRefresh = () => {
  searchQuery.value = '';
  statusFilter.value = '';
  dateRange.value = null;
  currentPage.value = 1;
  fetchCustomers();
};

// Handle export
const handleExport = () => {
  ElMessage.info('Export functionality will be implemented soon');
};

// Handle view detail
const handleViewDetail = (customer: any) => {
  selectedCustomer.value = customer;
  detailDialogVisible.value = true;
};

// Handle edit
const handleEdit = (customer: any) => {
  ElMessage.info('Edit functionality will be implemented soon');
};

// Pagination handlers
const handleSizeChange = (size: number) => {
  pageSize.value = size;
  currentPage.value = 1;
  fetchCustomers();
};

const handleCurrentChange = (page: number) => {
  currentPage.value = page;
  fetchCustomers();
};

// On mount
onMounted(() => {
  fetchCustomers();
});
</script>

<style scoped lang="scss">
@import '../styles/Customers.scss';
</style>
