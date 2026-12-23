<template>
  <div class="merchant-dashboard">
    <!-- Header -->
    <div class="dashboard-header">
      <div class="header-left">
        <div class="logo">Merchant Dashboard</div>
        <div class="breadcrumb">Home / Dashboard</div>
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
        <h1 class="section-title">Welcome back, Merchant!</h1>

        <!-- Stats Cards -->
        <div class="stats-grid">
          <div class="stat-card">
            <div class="stat-header">
              <span class="stat-title">Total Sales</span>
              <el-icon class="stat-icon sales"><TrendCharts /></el-icon>
            </div>
            <div class="stat-value">
              ￥{{ summaryData.totalSales.toFixed(2) }}
            </div>
            <div
              class="stat-change"
              :class="
                summaryData.salesChangeRate >= 0 ? 'positive' : 'negative'
              "
            >
              <el-icon
                ><CaretTop
                  v-if="summaryData.salesChangeRate >= 0" /><CaretBottom v-else
              /></el-icon>
              <span
                >{{ Math.abs(summaryData.salesChangeRate) }}% from last
                {{ summaryPeriod }}</span
              >
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-header">
              <span class="stat-title">Total Orders</span>
              <el-icon class="stat-icon orders"><Tickets /></el-icon>
            </div>
            <div class="stat-value">{{ summaryData.totalOrders }}</div>
            <div
              class="stat-change"
              :class="
                summaryData.ordersChangeRate >= 0 ? 'positive' : 'negative'
              "
            >
              <el-icon
                ><CaretTop
                  v-if="summaryData.ordersChangeRate >= 0" /><CaretBottom
                  v-else
              /></el-icon>
              <span
                >{{ Math.abs(summaryData.ordersChangeRate) }}% from last
                {{ summaryPeriod }}</span
              >
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-header">
              <span class="stat-title">Total Customers</span>
              <el-icon class="stat-icon customers"><User /></el-icon>
            </div>
            <div class="stat-value">{{ summaryData.totalCustomers }}</div>
            <div
              class="stat-change"
              :class="
                summaryData.customersChangeRate >= 0 ? 'positive' : 'negative'
              "
            >
              <el-icon
                ><CaretTop
                  v-if="summaryData.customersChangeRate >= 0" /><CaretBottom
                  v-else
              /></el-icon>
              <span
                >{{ Math.abs(summaryData.customersChangeRate) }}% from last
                {{ summaryPeriod }}</span
              >
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-header">
              <span class="stat-title">Total Products</span>
              <el-icon class="stat-icon products"><Goods /></el-icon>
            </div>
            <div class="stat-value">{{ summaryData.totalProducts }}</div>
            <div
              class="stat-change"
              :class="
                summaryData.productsChangeRate >= 0 ? 'positive' : 'negative'
              "
            >
              <el-icon
                ><CaretTop
                  v-if="summaryData.productsChangeRate >= 0" /><CaretBottom
                  v-else
              /></el-icon>
              <span
                >{{ Math.abs(summaryData.productsChangeRate) }}% from last
                {{ summaryPeriod }}</span
              >
            </div>
          </div>
        </div>

        <!-- Sales Overview Chart -->
        <div class="chart-section">
          <div class="chart-card">
            <div class="chart-header">
              <h3 class="chart-title">Sales Overview</h3>
              <el-select
                v-model="dashboardChartPeriod"
                placeholder="Period"
                size="small"
              >
                <el-option label="Week" value="week" />
                <el-option label="Month" value="month" />
                <el-option label="Year" value="year" />
              </el-select>
            </div>
            <div ref="dashboardChartRef" class="chart-container"></div>
          </div>
        </div>

        <!-- Recent Orders Table -->
        <div class="recent-orders" style="margin-top: 20px">
          <h2 class="table-title">Recent Orders</h2>

          <!-- You can display stats here if needed, optionally -->
          <div style="margin-bottom: 12px; display: flex; gap: 16px">
            <el-tag type="danger" effect="plain" round
              >Pending Shipment ({{ todoCounts.pendingShipmentCount }})</el-tag
            >
            <el-tag type="warning" effect="plain" round
              >Refunding ({{ todoCounts.refundingCount }})</el-tag
            >
            <el-tag type="info" effect="plain" round
              >Low Stock ({{ todoCounts.lowStockCount }})</el-tag
            >
            <el-tag type="success" effect="plain" round
              >New Orders Today ({{ todoCounts.todayNewOrderCount }})</el-tag
            >
          </div>

          <el-table :data="recentOrders" style="width: 100%">
            <el-table-column prop="orderNo" label="Order No" width="220" />
            <el-table-column prop="shippingName" label="Customer" width="120" />
            <el-table-column prop="createTime" label="Date" width="180">
              <template #default="scope">
                {{ new Date(scope.row.createTime).toLocaleString() }}
              </template>
            </el-table-column>
            <el-table-column prop="amount" label="Amount" width="120">
              <template #default="scope">
                ￥{{ scope.row.amount.toFixed(2) }}
              </template>
            </el-table-column>
            <el-table-column prop="orderStatus" label="Status" width="120">
              <template #default="scope">
                <el-tag
                  :type="scope.row.orderStatus === 2 ? 'warning' : 'info'"
                  effect="light"
                >
                  {{
                    scope.row.orderStatus === 2
                      ? "Pending"
                      : scope.row.orderStatus
                  }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="Actions" width="120">
              <template #default>
                <el-button type="primary" size="small" link> View </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, onUnmounted, nextTick, watch } from "vue";
import { useRouter } from "vue-router";
import * as echarts from "echarts";
import {
  TrendCharts,
  CaretTop,
  CaretBottom,
  Tickets,
  User,
  Goods,
  SwitchButton,
} from "@element-plus/icons-vue";
import { ElMessage } from "element-plus";
import Sidebar from "../component/Sidebar.vue";
import merchantRequest from "@/utils/merchantRequest";
import { useMerchantInfoStore } from '@/stores/merchant';

const router = useRouter();
const merchantStore = useMerchantInfoStore();

// Active menu state
const activeMenu = ref("dashboard");

// Set active menu and navigate
const setActiveMenu = (menu: string) => {
  activeMenu.value = menu;
  const routes: Record<string, string> = {
    dashboard: "/merchant/dashboard",
    products: "/merchant/products",
    orders: "/merchant/orders",
    customers: "/merchant/customers",
    analytics: "/merchant/analytics",
    settings: "/merchant/settings",
  };
  if (routes[menu]) {
    router.push(routes[menu]);
  }
};

// Chart reference
const dashboardChartRef = ref<HTMLElement>();

// Chart instance
let dashboardChart: echarts.ECharts | null = null;

// Summary data
const summaryPeriod = ref("month");
const summaryData = reactive({
  totalSales: 0,
  totalOrders: 0,
  totalCustomers: 0,
  totalProducts: 0,
  salesChangeRate: 0,
  ordersChangeRate: 0,
  customersChangeRate: 0,
  productsChangeRate: 0,
});

const fetchSummaryData = async () => {
  try {
    const res: any = await merchantRequest.get("/merchant/dashboard/summary", {
      params: { period: summaryPeriod.value },
    });
    if (res.statusCodeValue === 200 && res.body) {
      Object.assign(summaryData, res.body);
    }
  } catch (error) {
    console.error("Failed to fetch summary data:", error);
  }
};

// Chart period selection
type ChartPeriod = "week" | "month" | "year";
const dashboardChartPeriod = ref<ChartPeriod>("month");

// Fetch real sales overview data
const fetchSalesOverview = async () => {
  if (!dashboardChart) return;

  let groupBy = "day";
  if (dashboardChartPeriod.value === "month") groupBy = "week";
  if (dashboardChartPeriod.value === "year") groupBy = "month";

  try {
    dashboardChart.showLoading({ color: "#3b82f6" });
    const res: any = await merchantRequest.get(
      "/merchant/dashboard/sales-overview",
      {
        params: {
          period: dashboardChartPeriod.value,
          groupBy: groupBy,
        },
      }
    );
    if (res.statusCodeValue === 200 && res.body) {
      const {
        categories,
        salesSeries,
        ordersSeries,
        salesYAxisMax,
        ordersYAxisMax,
      } = res.body;
      renderDashboardChart(
        categories,
        salesSeries,
        ordersSeries,
        salesYAxisMax,
        ordersYAxisMax
      );
    }
  } catch (error) {
    console.error("Failed to fetch sales overview:", error);
  } finally {
    dashboardChart.hideLoading();
  }
};

// Make ref responsive for orders
const recentOrders = ref<any[]>([]);

// Store to hold todo counts
const todoCounts = reactive({
  pendingShipmentCount: 0,
  refundingCount: 0,
  lowStockCount: 0,
  todayNewOrderCount: 0,
});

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

const fetchTodoCounts = async () => {
  try {
    const res: any = await merchantRequest.get(
      "/merchant/dashboard/todo-counts",
      {
        params: {
          pageNum: 1,
          pageSize: 10,
          lowStockThreshold: 10,
        },
      }
    );
    if (res.statusCodeValue === 200 && res.body) {
      todoCounts.pendingShipmentCount = res.body.pendingShipmentCount || 0;
      todoCounts.refundingCount = res.body.refundingCount || 0;
      todoCounts.lowStockCount = res.body.lowStockCount || 0;
      todoCounts.todayNewOrderCount = res.body.todayNewOrderCount || 0;
      if (res.body.todoOrderPage && res.body.todoOrderPage.records) {
        recentOrders.value = res.body.todoOrderPage.records;
      }
    }
  } catch (error) {
    console.error("Failed to fetch todo counts:", error);
  }
};

// Initialize dashboard chart
const initDashboardChart = () => {
  if (!dashboardChartRef.value) return;

  dashboardChart = echarts.init(dashboardChartRef.value);
  fetchSalesOverview();
};

// Render real data into chart
const renderDashboardChart = (
  categories: string[],
  salesData: number[],
  ordersData: number[],
  salesMax: number,
  ordersMax: number
) => {
  if (!dashboardChart) return;

  const option: echarts.EChartsOption = {
    tooltip: {
      trigger: "axis",
      backgroundColor: "#fff",
      borderColor: "#e5e7eb",
      borderWidth: 1,
      textStyle: {
        color: "#374151",
        fontSize: 12,
      },
      padding: [8, 12],
      axisPointer: {
        type: "line",
        lineStyle: {
          color: "#d1d5db",
          type: "solid",
        },
      },
    },
    legend: {
      data: ["Sales", "Orders"],
      top: 0,
      textStyle: {
        color: "#6b7280",
        fontSize: 12,
      },
      itemGap: 20,
    },
    grid: {
      left: "3%",
      right: "4%",
      bottom: "3%",
      top: "12%",
      containLabel: true,
    },
    xAxis: {
      type: "category",
      boundaryGap: true,
      data: categories,
      axisLine: {
        lineStyle: {
          color: "#e5e7eb",
        },
      },
      axisLabel: {
        color: "#9ca3af",
        fontSize: 11,
      },
      axisTick: {
        show: false,
      },
    },
    yAxis: [
      {
        type: "value",
        name: "Sales",
        position: "left",
        max: salesMax || undefined,
        nameTextStyle: {
          color: "#9ca3af",
          fontSize: 11,
        },
        axisLine: {
          show: false,
        },
        axisLabel: {
          color: "#9ca3af",
          fontSize: 11,
          formatter: "￥{value}",
        },
        splitLine: {
          lineStyle: {
            color: "#f9fafb",
            type: "solid",
          },
        },
        axisTick: {
          show: false,
        },
      },
      {
        type: "value",
        name: "Orders",
        position: "right",
        max: ordersMax || undefined,
        nameTextStyle: {
          color: "#9ca3af",
          fontSize: 11,
        },
        axisLine: {
          show: false,
        },
        axisLabel: {
          color: "#9ca3af",
          fontSize: 11,
        },
        splitLine: {
          show: false,
        },
        axisTick: {
          show: false,
        },
      },
    ],
    series: [
      {
        name: "Sales",
        type: "line",
        smooth: true,
        symbol: "circle",
        symbolSize: 5,
        showSymbol: false,
        data: salesData,
        itemStyle: {
          color: "#3b82f6",
        },
        lineStyle: {
          width: 2,
          color: "#3b82f6",
        },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: "rgba(59, 130, 246, 0.08)" },
            { offset: 1, color: "rgba(59, 130, 246, 0)" },
          ]),
        },
        emphasis: {
          itemStyle: {
            color: "#3b82f6",
            borderColor: "#fff",
            borderWidth: 2,
          },
        },
      },
      {
        name: "Orders",
        type: "bar",
        yAxisIndex: 1,
        barWidth: "35%",
        barMaxWidth: 35,
        data: ordersData,
        itemStyle: {
          color: "#f87171",
          borderRadius: [4, 4, 0, 0],
        },
        emphasis: {
          itemStyle: {
            color: "#ef4444",
          },
        },
      },
    ],
    animationDuration: 800,
    animationEasing: "cubicOut",
  };

  dashboardChart.setOption(option);
};

// Handle window resize
const handleResize = () => {
  dashboardChart?.resize();
};

// Watch chart period change
watch(dashboardChartPeriod, () => {
  fetchSalesOverview();
});

onMounted(() => {
  fetchSummaryData();
  fetchTodoCounts();
  nextTick(() => {
    initDashboardChart();
    window.addEventListener("resize", handleResize);
  });
});

onUnmounted(() => {
  dashboardChart?.dispose();
  window.removeEventListener("resize", handleResize);
});
</script>

<style scoped lang="scss">
@import "../styles/Dashboard.scss";
</style>
