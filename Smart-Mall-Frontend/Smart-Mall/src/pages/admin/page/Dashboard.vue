<template>
  <div class="admin-dashboard">
    <!-- 管理员导航栏 -->
    <AdminNavbar />

    <!-- 页面内容 -->
    <div class="dashboard-content">
      <!-- 页面标题 -->
      <div class="dashboard-header">
        <h1 class="header-title">仪表盘</h1>
        <p class="header-subtitle">欢迎回来，管理员！这是您的系统概览。</p>
      </div>

      <!-- 统计卡片 -->
      <div class="stats-grid">
        <el-card class="stat-card" shadow="never">
          <div class="stat-icon bg-primary">
            <el-icon :size="28"><ShoppingCart /></el-icon>
          </div>
          <div class="stat-content">
            <h3 class="stat-value">{{ stats.orders.total }}</h3>
            <p class="stat-label">总订单数</p>
          </div>
          <span class="stat-trend positive">↑ {{ stats.orders.today }} 今日</span>
        </el-card>

        <el-card class="stat-card" shadow="never">
          <div class="stat-icon bg-success">
            <el-icon :size="28"><User /></el-icon>
          </div>
          <div class="stat-content">
            <h3 class="stat-value">{{ stats.users.total }}</h3>
            <p class="stat-label">总用户数</p>
          </div>
          <span class="stat-trend positive">↑ {{ stats.users.today }} 今日</span>
        </el-card>

        <el-card class="stat-card" shadow="never">
          <div class="stat-icon bg-warning">
            <el-icon :size="28"><Coin /></el-icon>
          </div>
          <div class="stat-content">
            <h3 class="stat-value">¥{{ stats.revenue.total }}</h3>
            <p class="stat-label">总营收</p>
          </div>
          <span class="stat-trend positive">↑ {{ stats.revenue.today }} 今日</span>
        </el-card>

        <el-card class="stat-card" shadow="never">
          <div class="stat-icon bg-info">
            <el-icon :size="28"><Bell /></el-icon>
          </div>
          <div class="stat-content">
            <h3 class="stat-value">{{ stats.notifications.total }}</h3>
            <p class="stat-label">系统通知</p>
          </div>
          <span class="stat-trend negative"
            >↓ {{ stats.notifications.pending }} 待处理</span
          >
        </el-card>
      </div>

      <!-- 图表部分 -->
      <div class="charts-section">
        <h2 class="section-title">数据可视化</h2>
        <div class="charts-grid">
          <!-- 订单数量折线图 -->
          <el-card class="chart-card" shadow="never">
            <div class="chart-header">
              <h3 class="chart-title">订单数量趋势</h3>
              <span class="chart-period">最近7天</span>
            </div>
            <div ref="orderChartRef" class="chart-container"></div>
          </el-card>

          <!-- 用户增长折线图 -->
          <el-card class="chart-card" shadow="never">
            <div class="chart-header">
              <h3 class="chart-title">用户增长趋势</h3>
              <span class="chart-period">最近7天</span>
            </div>
            <div ref="userChartRef" class="chart-container"></div>
          </el-card>

          <!-- 营收折线图 -->
          <el-card class="chart-card" shadow="never">
            <div class="chart-header">
              <h3 class="chart-title">营收趋势</h3>
              <span class="chart-period">最近7天</span>
            </div>
            <div ref="revenueChartRef" class="chart-container"></div>
          </el-card>

          <!-- 商品销量占比图 -->
          <el-card class="chart-card" shadow="never">
            <div class="chart-header">
              <h3 class="chart-title">商品销量占比</h3>
              <span class="chart-period">按分类</span>
            </div>
            <div ref="salesChartRef" class="chart-container"></div>
          </el-card>
        </div>
      </div>

      <!-- 快捷操作 -->
      <div class="quick-actions-section">
        <h2 class="section-title">快捷操作</h2>
        <div class="actions-grid">
          <el-card class="action-card" @click="handleAction('orders')">
            <el-icon class="action-icon" :size="36"><List /></el-icon>
            <h3 class="action-title">订单管理</h3>
            <p class="action-desc">查看和管理所有订单</p>
          </el-card>

          <el-card class="action-card" @click="handleAction('products')">
            <el-icon class="action-icon" :size="36"><Box /></el-icon>
            <h3 class="action-title">商品管理</h3>
            <p class="action-desc">添加和管理商品信息</p>
          </el-card>

          <el-card class="action-card" @click="handleAction('users')">
            <el-icon class="action-icon" :size="36"><UserFilled /></el-icon>
            <h3 class="action-title">用户管理</h3>
            <p class="action-desc">查看和管理用户信息</p>
          </el-card>

          <el-card class="action-card" @click="handleAction('settings')">
            <el-icon class="action-icon" :size="36"><Setting /></el-icon>
            <h3 class="action-title">系统设置</h3>
            <p class="action-desc">配置系统参数和选项</p>
          </el-card>
        </div>
      </div>

      <!-- 最近活动 -->
      <div class="recent-activity-section">
        <h2 class="section-title">最近活动</h2>
        <div class="activity-list">
          <div
            v-for="(activity, index) in recentActivities"
            :key="index"
            class="activity-item"
          >
            <div class="activity-icon" :class="`icon-${activity.icon}`">
              <el-icon :size="24">
                <component :is="getActivityIcon(activity.icon)" />
              </el-icon>
            </div>
            <div class="activity-content">
              <h4 class="activity-title">{{ activity.title }}</h4>
              <p class="activity-desc">{{ activity.description }}</p>
              <p class="activity-time">{{ activity.time }}</p>
            </div>
            <div class="activity-action">
              <el-button type="primary" link @click="handleActivityClick(activity)">
                查看详情
              </el-button>
            </div>
          </div>
        </div>
      </div>

      <!-- 系统状态 -->
      <div class="system-status-section">
        <h2 class="section-title">系统状态</h2>
        <div class="status-grid">
          <div class="status-item">
            <div class="status-icon status-ok">
              <el-icon><Check /></el-icon>
            </div>
            <div class="status-info">
              <p class="status-label">服务器状态</p>
              <p class="status-value">运行正常</p>
            </div>
          </div>

          <div class="status-item">
            <div class="status-icon status-ok">
              <el-icon><DataAnalysis /></el-icon>
            </div>
            <div class="status-info">
              <p class="status-label">数据库状态</p>
              <p class="status-value">连接正常</p>
            </div>
          </div>

          <div class="status-item">
            <div class="status-icon status-ok">
              <el-icon><Lock /></el-icon>
            </div>
            <div class="status-info">
              <p class="status-label">安全状态</p>
              <p class="status-value">系统安全</p>
            </div>
          </div>

          <!-- <div class="status-item">
            <div class="status-icon status-warning">
              <el-icon><Warning /></el-icon>
            </div>
            <div class="status-info">
              <p class="status-label">存储空间</p>
              <p class="status-value">75% 使用中</p>
            </div>
          </div> -->
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, onUnmounted } from "vue";
import * as echarts from "echarts";
import {
  ShoppingCart,
  User,
  Coin,
  Bell,
  List,
  Box,
  UserFilled,
  Setting,
  Check,
  DataAnalysis,
  Lock,
  Warning,
} from "@element-plus/icons-vue";
import AdminNavbar from "../component/AdminNavbar.vue";
import { getDashboardSummary, getOrderTrend, getUserTrend, getRevenueTrend, getSalesCategoryRatio } from "@/admin/service/AdminDashboardService";

// 统计数据
const stats = ref({
  orders: {
    total: 0,
    today: 0,
    week: 0,
    month: 0,
  },
  users: {
    total: 0,
    today: 0,
    week: 0,
    month: 0,
  },
  revenue: {
    total: 0,
    today: 0,
    week: 0,
    month: 0,
  },
  notifications: {
    total: 0,
    pending: 0,
    read: 0,
  },
});

// 最近活动数据
const recentActivities = ref([
  {
    id: 1,
    title: "新订单 #ORD20241101",
    description: "用户张三下单购买商品，金额 ¥299.00",
    icon: "order",
    time: "10分钟前",
    action: "orders",
  },
  {
    id: 2,
    title: "新用户注册",
    description: "用户李四完成注册，手机号 138****1234",
    icon: "user",
    time: "30分钟前",
    action: "users",
  },
  {
    id: 3,
    title: "订单发货",
    description: "订单 #ORD20241100 已发货，快递单号: SF123456789",
    icon: "order",
    time: "1小时前",
    action: "orders",
  },
  {
    id: 4,
    title: "系统通知",
    description: "服务器备份任务成功完成",
    icon: "notification",
    time: "2小时前",
    action: "system",
  },
  {
    id: 5,
    title: "用户评价",
    description: "用户王五对商品进行了评价",
    icon: "user",
    time: "3小时前",
    action: "products",
  },
]);

// 获取活动图标
const getActivityIcon = (icon: string) => {
  const icons: Record<string, any> = {
    order: ShoppingCart,
    user: User,
    revenue: Coin,
    notification: Bell,
  };
  return icons[icon] || Bell;
};

// 获取统计数据
const fetchDashboardSummary = async () => {
  try {
    const res = await getDashboardSummary() as any;
    if (res) {
      stats.value.orders.total = res.totalOrders || 0;
      stats.value.orders.today = res.todayNewOrders || 0;

      stats.value.users.total = res.totalUsers || 0;
      stats.value.users.today = res.todayNewUsers || 0;

      stats.value.revenue.total = res.totalRevenue || 0;
      stats.value.revenue.today = res.todayRevenue || 0;

      stats.value.notifications.total = res.totalNotifications || 0;
      stats.value.notifications.pending = res.pendingTasks || 0;
    }
  } catch (error) {
    console.error("获取仪表盘统计数据失败", error);
  }
};

// 处理快捷操作点击
const handleAction = (action: string) => {
  console.log("Action clicked:", action);
  // TODO: 根据不同操作进行路由跳转或弹窗
  switch (action) {
    case "orders":
      // router.push('/admin/orders');
      break;
    case "products":
      // router.push('/admin/products');
      break;
    case "users":
      // router.push('/admin/users');
      break;
    case "settings":
      // router.push('/admin/settings');
      break;
  }
};

// 图表引用
const orderChartRef = ref<HTMLElement>();
const userChartRef = ref<HTMLElement>();
const revenueChartRef = ref<HTMLElement>();
const salesChartRef = ref<HTMLElement>();

// 图表实例
let orderChart: echarts.ECharts | null = null;
let userChart: echarts.ECharts | null = null;
let revenueChart: echarts.ECharts | null = null;
let salesChart: echarts.ECharts | null = null;

// 图表数据
const chartData = reactive({
  dates: [] as string[],
  orders: [] as number[],
  users: [] as number[],
  revenue: [] as number[]
});

// 获取订单趋势
const fetchOrderTrend = async () => {
  try {
    const res = await getOrderTrend({ days: 7 }) as any;
    if (res) {
      let dates: string[] = [];
      let counts: number[] = [];

      // 情况1：返回数组 [{date: '04-17', count: 12}] 或 [{'04-17': 12}]
      if (Array.isArray(res)) {
        res.forEach((item: any) => {
          if (item.date !== undefined || item.key !== undefined) {
            dates.push(item.date || item.key || item.name);
            counts.push(item.count || item.value || item.total || item.orders || 0);
          } else {
            // [{ "04-17": 12 }]
            const key = Object.keys(item)[0];
            if (key !== undefined) {
              dates.push(key);
              counts.push(item[key] || 0);
            }
          }
        });
      } 
      // 情况2：返回对象 { "04-17": 12, "04-18": 15 }
      else if (typeof res === 'object' && !res.dates) {
        dates = Object.keys(res);
        counts = Object.values(res) as number[];
      }
      // 情况3：返回 { dates: [...], counts: [...] }
      else if (res.dates) {
        dates = res.dates;
        counts = res.counts || res.orders || res.values || [];
      }

      if (dates.length > 0) {
        chartData.dates = dates;
        chartData.orders = counts;
        
        if (orderChart) {
          orderChart.setOption({
            xAxis: { data: chartData.dates },
            series: [{ data: chartData.orders }]
          });
        }
      }
    }
  } catch (error) {
    console.error("获取订单趋势失败", error);
  }
};

// 获取用户增长趋势
const fetchUserTrend = async () => {
  try {
    const res = await getUserTrend({ days: 7 }) as any;
    if (res && res.dates && res.values) {
      chartData.users = (res.values as Array<number | string>).map((value) =>
        Math.max(0, Math.round(Number(value) || 0))
      );
      if (userChart) {
        userChart.setOption({
          xAxis: { data: res.dates },
          series: [{ data: chartData.users }]
        });
      }
    }
  } catch (error) {
    console.error("获取用户增长趋势失败", error);
  }
};

// 获取营收趋势
const fetchRevenueTrend = async () => {
  try {
    const res = await getRevenueTrend({ days: 7, mode: 'amount' }) as any;
    if (res && res.dates && res.values) {
      chartData.revenue = res.values;
      if (revenueChart) {
        revenueChart.setOption({
          xAxis: { data: res.dates },
          series: [{ data: res.values }]
        });
      }
    }
  } catch (error) {
    console.error("获取营收趋势失败", error);
  }
};

// 获取商品分类销量占比
const fetchSalesCategoryRatio = async () => {
  try {
    const res = await getSalesCategoryRatio({ days: 7, mode: 'count' }) as any;
    if (res && res.items) {
      const data = res.items.map((item: any) => ({
        name: item.categoryName,
        value: item.value
      }));
      
      salesData.splice(0, salesData.length, ...data); // 更新底层数组引用以备重绘时读取
      
      if (salesChart) {
        salesChart.setOption({
          series: [{
            data: data
          }]
        });
      }
    }
  } catch (error) {
    console.error("获取商品分类销量占比失败", error);
  }
};

// 商品分类销量数据
const salesData: { name: string; value: number }[] = [];

// 初始化图表
const initCharts = () => {
  // 订单数量折线图
  if (orderChartRef.value) {
    orderChart = echarts.init(orderChartRef.value);
    orderChart.setOption({
      tooltip: {
        trigger: 'axis',
        axisPointer: {
          type: 'cross',
          label: {
            backgroundColor: '#6a7985'
          }
        },
        formatter: (params: any) => {
          const point = Array.isArray(params) ? params[0] : params;
          return `${point.name}<br/>${point.seriesName}: ${Math.round(Number(point.value) || 0)} 单`;
        }
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: chartData.dates
      },
      yAxis: {
        type: 'value',
        minInterval: 1,
        axisLabel: {
          formatter: (value: number) => `${Math.round(value)} 单`
        }
      },
      series: [{
        name: '订单数',
        type: 'line',
        stack: 'Total',
        areaStyle: {
          opacity: 0.3
        },
        data: chartData.orders,
        lineStyle: {
          color: '#409EFF'
        },
        itemStyle: {
          color: '#409EFF'
        }
      }]
    });
  }

  // 用户增长折线图
  if (userChartRef.value) {
    userChart = echarts.init(userChartRef.value);
    userChart.setOption({
      tooltip: {
        trigger: 'axis',
        axisPointer: {
          type: 'cross',
          label: {
            backgroundColor: '#6a7985'
          }
        },
        formatter: (params: any) => {
          const point = Array.isArray(params) ? params[0] : params;
          return `${point.name}<br/>${point.seriesName}: ${Math.round(Number(point.value) || 0)} 人`;
        }
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: chartData.dates
      },
      yAxis: {
        type: 'value',
        minInterval: 1,
        axisLabel: {
          formatter: (value: number) => `${Math.round(value)} 人`
        }
      },
      series: [{
        name: '新增用户',
        type: 'line',
        stack: 'Total',
        areaStyle: {
          opacity: 0.3
        },
        data: chartData.users,
        lineStyle: {
          color: '#67C23A'
        },
        itemStyle: {
          color: '#67C23A'
        }
      }]
    });
  }

  // 营收折线图
  if (revenueChartRef.value) {
    revenueChart = echarts.init(revenueChartRef.value);
    revenueChart.setOption({
      tooltip: {
        trigger: 'axis',
        axisPointer: {
          type: 'cross',
          label: {
            backgroundColor: '#6a7985'
          }
        },
        formatter: function(params: any) {
          return params[0].name + '<br/>' + params[0].seriesName + ': ¥' + params[0].value;
        }
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: chartData.dates
      },
      yAxis: {
        type: 'value',
        axisLabel: {
          formatter: (value: number) => `¥${Number(value).toFixed(2)} 元`
        }
      },
      series: [{
        name: '营收',
        type: 'line',
        stack: 'Total',
        areaStyle: {
          opacity: 0.3
        },
        data: chartData.revenue,
        lineStyle: {
          color: '#E6A23C'
        },
        itemStyle: {
          color: '#E6A23C'
        }
      }]
    });
  }

  // 商品销量占比图
  if (salesChartRef.value) {
    salesChart = echarts.init(salesChartRef.value);
    // 使用与页面风格一致的颜色方案
    const colors = ['#409EFF', '#67C23A', '#E6A23C', '#909399', '#F56C6C', '#722ED1'];
    
    salesChart.setOption({
      tooltip: {
        trigger: 'item',
        formatter: '{a} <br/>{b}: {c} ({d}%)',
        backgroundColor: 'rgba(255, 255, 255, 0.9)',
        borderColor: '#e4e7ed',
        borderWidth: 1,
        textStyle: {
          color: '#303133'
        }
      },
      legend: {
        orient: 'horizontal',
        bottom: '5%',
        left: 'center',
        itemWidth: 12,
        itemHeight: 12,
        textStyle: {
          color: '#606266',
          fontSize: 12
        }
      },
      series: [{
        name: '商品销量',
        type: 'pie',
        radius: ['40%', '70%'], // 使用环形图，更现代
        center: ['50%', '45%'],
        data: salesData,
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 4,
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
            fontSize: '16',
            fontWeight: 'bold'
          },
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.3)'
          }
        },
        labelLine: {
          show: false
        },
        animationType: 'scale',
        animationEasing: 'elasticOut',
        animationDelay: function(idx: number) {
          return Math.random() * 200;
        },
        color: colors
      }]
    });
  }
};

// 处理窗口 resize
const handleResize = () => {
  orderChart?.resize();
  userChart?.resize();
  revenueChart?.resize();
  salesChart?.resize();
};

// 生命周期钩子
onMounted(() => {
  initCharts();
  window.addEventListener('resize', handleResize);
});

onUnmounted(() => {
  window.removeEventListener('resize', handleResize);
  orderChart?.dispose();
  userChart?.dispose();
  revenueChart?.dispose();
  salesChart?.dispose();
});

// 处理活动点击
const handleActivityClick = (activity: any) => {
  console.log("Activity clicked:", activity);
  // TODO: 根据活动类型进行相应操作
};

onMounted(() => {
  fetchDashboardSummary();
  fetchOrderTrend();
  fetchUserTrend();
  fetchRevenueTrend();
  fetchSalesCategoryRatio();
});
</script>

<style scoped lang="scss">
@import "../styles/dashboard.scss";
</style>
