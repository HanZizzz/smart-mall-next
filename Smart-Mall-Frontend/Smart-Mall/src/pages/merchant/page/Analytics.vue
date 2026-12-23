<template>
  <div class="merchant-analytics">
    <!-- Header -->
    <div class="dashboard-header">
      <div class="header-left">
        <div class="logo">Merchant Dashboard</div>
        <div class="breadcrumb">Home / Analytics</div>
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
        <!-- Section Title -->
        <h1 class="section-title">Analytics & Reports</h1>

        <!-- Stats Cards -->
        <div class="stats-grid">
          <div class="stat-card">
            <div class="stat-header">
              <span class="stat-title">Total Revenue</span>
              <el-icon class="stat-icon revenue"><Money /></el-icon>
            </div>
            <div class="stat-value">￥{{ summaryData.totalSales.toFixed(2) }}</div>
            <div class="stat-change" :class="summaryData.salesChangeRate >= 0 ? 'positive' : 'negative'">
              <el-icon><CaretTop v-if="summaryData.salesChangeRate >= 0" /><CaretBottom v-else /></el-icon>
              <span>{{ Math.abs(summaryData.salesChangeRate) }}% from last month</span>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-header">
              <span class="stat-title">Total Orders</span>
              <el-icon class="stat-icon orders"><Tickets /></el-icon>
            </div>
            <div class="stat-value">{{ summaryData.totalOrders }}</div>
            <div class="stat-change" :class="summaryData.ordersChangeRate >= 0 ? 'positive' : 'negative'">
              <el-icon><CaretTop v-if="summaryData.ordersChangeRate >= 0" /><CaretBottom v-else /></el-icon>
              <span>{{ Math.abs(summaryData.ordersChangeRate) }}% from last month</span>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-header">
              <span class="stat-title">Total Customers</span>
              <el-icon class="stat-icon customers"><User /></el-icon>
            </div>
            <div class="stat-value">{{ summaryData.totalCustomers }}</div>
            <div class="stat-change" :class="summaryData.customersChangeRate >= 0 ? 'positive' : 'negative'">
              <el-icon><CaretTop v-if="summaryData.customersChangeRate >= 0" /><CaretBottom v-else /></el-icon>
              <span>{{ Math.abs(summaryData.customersChangeRate) }}% from last month</span>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-header">
              <span class="stat-title">Products Sold</span>
              <el-icon class="stat-icon products"><Goods /></el-icon>
            </div>
            <div class="stat-value">{{ summaryData.totalProducts }}</div>
            <div class="stat-change" :class="summaryData.productsChangeRate >= 0 ? 'positive' : 'negative'">
              <el-icon><CaretTop v-if="summaryData.productsChangeRate >= 0" /><CaretBottom v-else /></el-icon>
              <span>{{ Math.abs(summaryData.productsChangeRate) }}% from last month</span>
            </div>
          </div>
        </div>

        <!-- Charts Row -->
        <div class="charts-section">
          <div class="chart-card">
            <div class="chart-header">
              <h3 class="chart-title">Sales Trend</h3>
              <el-select v-model="salesChartType" placeholder="Chart Type" size="small" @change="updateSalesChart">
                <el-option label="Line" value="line" />
                <el-option label="Bar" value="bar" />
              </el-select>
            </div>
            <div ref="salesChartRef" class="chart-container"></div>
          </div>

          <div class="chart-card">
            <div class="chart-header">
              <h3 class="chart-title">Sales by Category</h3>
            </div>
            <div ref="categoryChartRef" class="chart-container"></div>
          </div>
        </div>

        <!-- Top Products and Recent Orders -->
        <div class="data-tables-section">
          <div class="table-card">
            <div class="table-header">
              <h3 class="table-title">Top Selling Products</h3>
              <el-button type="primary" size="small" link>View All</el-button>
            </div>
            <el-table :data="topProducts" style="width: 100%">
              <el-table-column prop="rank" label="Rank" width="80">
                <template #default="scope">
                  <span class="rank-badge" :class="'rank-' + scope.row.rank">#{{ scope.row.rank }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="productName" label="Product" />
              <el-table-column prop="salesVolume" label="Units Sold" width="120" />
              <el-table-column prop="revenue" label="Revenue" width="140">
                <template #default="scope">
                  <span class="revenue-text">￥{{ scope.row.revenue.toFixed(2) }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="orders" label="Orders" width="100" />
            </el-table>
          </div>

          <div class="table-card">
            <div class="table-header">
              <h3 class="table-title">Recent Sales</h3>
              <el-button type="primary" size="small" link>View All</el-button>
            </div>
            <el-table :data="recentSales" style="width: 100%">
              <el-table-column prop="orderNo" label="Order ID" width="180" />
              <el-table-column prop="productName" label="Product" />
              <el-table-column prop="amount" label="Amount" width="120">
                <template #default="scope">
                  <span class="amount-text">￥{{ scope.row.amount.toFixed(2) }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="status" label="Status" width="100">
                <template #default="scope">
                  <el-tag :type="getStatusTagType(scope.row.status)" size="small" effect="light">
                    {{ scope.row.status }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="time" label="Date" width="160">
                 <template #default="scope">
                  {{ new Date(scope.row.time).toLocaleString() }}
                 </template>
              </el-table-column>
            </el-table>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, onUnmounted, nextTick, watch } from 'vue';
import { useRouter } from 'vue-router';
import * as echarts from 'echarts';
import {
  Money,
  Tickets,
  User,
  Goods,
  CaretTop,
  CaretBottom
} from '@element-plus/icons-vue';
import Sidebar from '../component/Sidebar.vue';
import merchantRequest from '@/utils/merchantRequest';
import { ElMessage } from "element-plus";
import { useMerchantInfoStore } from '@/stores/merchant';

const router = useRouter();

// Active menu state
const activeMenu = ref('analytics');
const merchantStore = useMerchantInfoStore();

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

// Chart references
const salesChartRef = ref<HTMLElement>();
const categoryChartRef = ref<HTMLElement>();

// Chart instances
let salesChart: echarts.ECharts | null = null;
let categoryChart: echarts.ECharts | null = null;

// Chart type selection
type ChartType = 'line' | 'bar';
const salesChartType = ref<ChartType>('line');

// Stats data (from real API)
const summaryData = reactive({
  totalSales: 0,
  totalOrders: 0,
  totalCustomers: 0,
  totalProducts: 0,
  salesChangeRate: 0,
  ordersChangeRate: 0,
  customersChangeRate: 0,
  productsChangeRate: 0
});

const fetchSummaryData = async () => {
  try {
    const res: any = await merchantRequest.get('/merchant/dashboard/summary', {
      params: { period: 'month' }
    });
    if (res.statusCodeValue === 200 && res.body) {
      Object.assign(summaryData, res.body);
    }
  } catch (error) {
    console.error('Failed to fetch summary data:', error);
  }
};

// Chart data reactive reference
const salesData = reactive({
  categories: [] as string[],
  salesSeries: [] as number[]
});

const fetchSalesOverview = async () => {
  try {
    const res: any = await merchantRequest.get('/merchant/dashboard/sales-overview', {
      params: { 
        period: 'month',
        groupBy: 'week'
      }
    });
    if (res.statusCodeValue === 200 && res.body) {
      salesData.categories = res.body.categories;
      salesData.salesSeries = res.body.salesSeries;
      updateSalesChart();
    }
  } catch (error) {
    console.error('Failed to fetch sales overview:', error);
  }
};

const categoryData = ref<any[]>([]);

const fetchCategoryData = async () => {
  try {
    const res: any = await merchantRequest.get('/merchant/analytics/sales-by-category', {
      params: { period: 'month' }
    });
    if (res.statusCodeValue === 200 && res.body) {
      categoryData.value = res.body.map((item: any) => ({
        name: item.categoryName,
        value: item.proportion, // Use proportion for pie slice
        salesAmount: item.salesAmount,
        orderCount: item.orderCount
      }));
      updateCategoryChart();
    }
  } catch (error) {
    console.error('Failed to fetch category data:', error);
  }
};

// Top products data
const topProducts = ref<any[]>([]);

const fetchTopProducts = async () => {
  try {
    const res: any = await merchantRequest.get('/merchant/analytics/top-selling-products', {
      params: { 
        period: 'month',
        pageNum: 1,
        pageSize: 10
      }
    });
    if (res.statusCodeValue === 200 && res.body && res.body.records) {
      topProducts.value = res.body.records.map((item: any, index: number) => ({
        ...item,
        rank: index + 1
      }));
    }
  } catch (error) {
    console.error('Failed to fetch top products:', error);
  }
};

// Recent sales data
const recentSales = ref<any[]>([]);

const fetchRecentSales = async () => {
  try {
    const res: any = await merchantRequest.get('/merchant/analytics/recent-sales', {
      params: { 
        period: 'month',
        pageNum: 1,
        pageSize: 10
      }
    });
    if (res.statusCodeValue === 200 && res.body && res.body.records) {
      recentSales.value = res.body.records;
    }
  } catch (error) {
    console.error('Failed to fetch recent sales:', error);
  }
};

// Get status tag type
const getStatusTagType = (status: string) => {
  const typeMap: Record<string, any> = {
    '已完成': 'success',
    '待发货': 'warning',
    '已发货': 'primary',
    '已取消': 'info'
  };
  return typeMap[status] || 'info';
};

// Initialize sales chart
const initSalesChart = () => {
  if (!salesChartRef.value) return;
  
  salesChart = echarts.init(salesChartRef.value);
  updateSalesChart();
};

// Update sales chart
const updateSalesChart = () => {
  if (!salesChart) return;
  
  const option: echarts.EChartsOption = {
    tooltip: {
      trigger: 'axis',
      backgroundColor: '#fff',
      borderColor: '#e5e7eb',
      borderWidth: 1,
      textStyle: {
        color: '#374151',
        fontSize: 12
      },
      padding: [8, 12]
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '5%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: salesChartType.value === 'bar',
      data: salesData.categories,
      axisLine: {
        lineStyle: {
          color: '#e5e7eb'
        }
      },
      axisLabel: {
        color: '#9ca3af',
        fontSize: 11
      },
      axisTick: {
        show: false
      }
    },
    yAxis: {
      type: 'value',
      axisLine: {
        show: false
      },
      axisLabel: {
        color: '#9ca3af',
        fontSize: 11,
        formatter: '￥{value}'
      },
      splitLine: {
        lineStyle: {
          color: '#f9fafb',
          type: 'solid'
        }
      },
      axisTick: {
        show: false
      }
    },
    series: [
      {
        name: 'Sales',
        type: salesChartType.value,
        data: salesData.salesSeries,
        smooth: true,
        symbol: 'circle',
        symbolSize: 5,
        showSymbol: false,
        itemStyle: {
          color: '#3b82f6',
          borderRadius: salesChartType.value === 'bar' ? [4, 4, 0, 0] : undefined
        },
        lineStyle: salesChartType.value === 'line' ? {
          width: 2,
          color: '#3b82f6'
        } : undefined,
        areaStyle: salesChartType.value === 'line' ? {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(59, 130, 246, 0.08)' },
            { offset: 1, color: 'rgba(59, 130, 246, 0)' }
          ])
        } : undefined,
        emphasis: {
          itemStyle: {
            color: '#2563eb'
          }
        },
        barWidth: salesChartType.value === 'bar' ? '35%' : undefined,
        barMaxWidth: salesChartType.value === 'bar' ? 35 : undefined
      }
    ],
    animationDuration: 800,
    animationEasing: 'cubicOut'
  };
  
  salesChart.setOption(option);
};

// Initialize category chart
const initCategoryChart = () => {
  if (!categoryChartRef.value) return;
  
  categoryChart = echarts.init(categoryChartRef.value);
  updateCategoryChart();
};

const updateCategoryChart = () => {
  if (!categoryChart) return;
  
  const option: echarts.EChartsOption = {
    tooltip: {
      trigger: 'item',
      backgroundColor: '#fff',
      borderColor: '#e5e7eb',
      borderWidth: 1,
      textStyle: {
        color: '#374151',
        fontSize: 12
      },
      padding: [8, 12],
      formatter: '{a} <br/>{b}: {c}%'
    },
    legend: {
      orient: 'vertical',
      right: '8%',
      top: 'center',
      textStyle: {
        color: '#6b7280',
        fontSize: 12
      },
      itemGap: 16,
      itemWidth: 12,
      itemHeight: 12
    },
    series: [
      {
        name: 'Sales Category',
        type: 'pie',
        radius: ['45%', '70%'],
        center: ['35%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 6,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false,
          position: 'center'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 14,
            fontWeight: 600,
            color: '#111827'
          },
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.1)'
          }
        },
        labelLine: {
          show: false
        },
        data: categoryData.value,
        color: ['#3b82f6', '#10b981', '#f59e0b', '#ef4444', '#6b7280', '#8b5cf6', '#ec4899', '#14b8a6']
      }
    ],
    animationDuration: 800,
    animationEasing: 'cubicOut'
  };
  
  categoryChart.setOption(option);
};

// Handle window resize
const handleResize = () => {
  salesChart?.resize();
  categoryChart?.resize();
};

onMounted(() => {
  fetchSummaryData();
  fetchSalesOverview();
  fetchCategoryData();
  fetchTopProducts();
  fetchRecentSales();
  nextTick(() => {
    initSalesChart();
    initCategoryChart();
    window.addEventListener('resize', handleResize);
  });
});

onUnmounted(() => {
  salesChart?.dispose();
  categoryChart?.dispose();
  window.removeEventListener('resize', handleResize);
});
</script>

<style scoped lang="scss">
@import '../styles/Analytics.scss';
</style>
