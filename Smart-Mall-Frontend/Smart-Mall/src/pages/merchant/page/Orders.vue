<template>
  <div class="merchant-orders">
    <!-- Header -->
    <div class="dashboard-header">
      <div class="header-left">
        <div class="logo">Merchant Dashboard</div>
        <div class="breadcrumb">Home / Orders</div>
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
        <div class="orders-header">
          <h1 class="header-title">Order Management</h1>
          <p class="header-subtitle">
            Manage your orders, view details, process shipments
          </p>
        </div>

        <!-- 工具栏 -->
        <div class="orders-toolbar">
          <!-- <div class="toolbar-left">
            <el-input
              v-model="searchKeyword"
              placeholder="搜索订单号、用户名..."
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
              placeholder="订单状态"
              clearable
              class="status-filter"
              style="width: 150px"
              size="default"
            >
              <el-option label="全部" value="" />
              <el-option label="待付款" value="1" />
              <el-option label="待发货" value="2" />
              <el-option label="待收货" value="3" />
              <el-option label="已完成" value="4" />
              <el-option label="已取消" value="5" />
            </el-select>

            <el-date-picker
              v-model="dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              class="date-filter"
              style="width: 220px"
              size="default"
            />
          </div> -->

          <div class="toolbar-right">
            <el-button
              type="info"
              :icon="Refresh"
              @click="handleRefresh"
              :loading="loading"
            >
              Refresh
            </el-button>
            <el-button type="primary" :icon="Download" @click="handleExport">
              Export
            </el-button>
          </div>
        </div>

        <!-- 订单列表 -->
        <div class="orders-table" v-loading="loading">
          <el-table v-if="orders.length > 0" :data="orders" stripe style="width: 100%">
            <el-table-column prop="orderInfoId" label="订单ID" width="100" />
            <el-table-column prop="orderNo" label="订单号" width="200" />
            <el-table-column prop="productName" label="商品名称" width="180" />
            <el-table-column prop="quantity" label="数量" width="80" align="center" />
            <el-table-column prop="productPrice" label="单价" width="120" align="right">
              <template #default="{ row }">
                <span class="amount-text">¥{{ row.productPrice.toFixed(2) }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="subtotal" label="小计" width="120" align="right">
              <template #default="{ row }">
                <span class="amount-text">¥{{ row.subtotal.toFixed(2) }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="paymentStatus" label="支付状态" width="120">
              <template #default="{ row }">
                <el-tag
                  :type="getPaymentStatusTagType(row.paymentStatus)"
                  effect="plain"
                  class="status-badge"
                >
                  {{ getPaymentStatusText(row.paymentStatus) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="orderStatus" label="订单状态" width="120">
              <template #default="{ row }">
                <el-tag
                  :type="getStatusTagType(row.orderStatus)"
                  effect="plain"
                  class="status-badge"
                >
                  {{ getStatusText(row.orderStatus) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="下单时间" width="180" />

            <el-table-column fixed="right" class-name="order-actions-cell" width="200">
              <template #default="{ row }">
                <el-button type="primary" size="small" @click="handleView(row)">
                  View
                </el-button>
                <el-button
                  type="success"
                  size="small"
                  @click="handleShip(row)"
                  v-if="row.orderStatus === 2"
                >
                  Ship
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <!-- 空状态 -->
          <div v-else class="empty-state">
            <div class="empty-icon">
              <el-icon :size="64">
                <ShoppingCart />
              </el-icon>
            </div>
            <h3 class="empty-title">暂无订单</h3>
            <p class="empty-desc">暂无订单数据</p>
          </div>

          <!-- 分页 -->
          <div class="table-footer">
            <div class="total-info">
              共 <span class="total-count">{{ total }}</span> 个订单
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

        <!-- 订单详情弹窗 -->
        <el-dialog
          v-model="dialogVisible"
          title="订单详情"
          width="950px"
          class="order-detail-modal"
          :close-on-click-modal="false"
          center
        >
          <div v-if="selectedOrder" class="order-detail">
            <!-- 订单状态概览 -->
            <div class="order-overview">
              <div class="order-status-card">
                <div class="status-item">
                  <div class="status-label">订单状态</div>
                  <el-tag
                    :type="getStatusTagType(selectedOrder.orderStatus)"
                    effect="plain"
                    class="status-badge"
                  >
                    {{ getStatusText(selectedOrder.orderStatus) }}
                  </el-tag>
                </div>
                <div class="status-item">
                  <div class="status-label">支付状态</div>
                  <el-tag
                    :type="getPaymentStatusTagType(selectedOrder.paymentStatus)"
                    effect="plain"
                    class="status-badge"
                  >
                    {{ getPaymentStatusText(selectedOrder.paymentStatus) }}
                  </el-tag>
                </div>
                <div class="status-item">
                  <div class="status-label">订单号</div>
                  <div class="status-value">{{ selectedOrder.orderNo }}</div>
                </div>
                <div class="status-item">
                  <div class="status-label">下单用户</div>
                  <div class="status-value">{{ selectedOrder.shippingName }}</div>
                </div>
              </div>
            </div>

            <!-- 订单信息 -->
            <div class="order-info-section">
              <h3 class="section-title">订单信息</h3>
              <div class="info-grid">
                <div class="info-item">
                  <span class="info-label">下单时间</span>
                  <span class="info-value">{{ selectedOrder.createTime }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">更新时间</span>
                  <span class="info-value">{{ selectedOrder.updateTime }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">支付时间</span>
                  <span class="info-value">{{ selectedOrder.paidTime || "未支付" }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">发货时间</span>
                  <span class="info-value">{{ selectedOrder.shippedTime || "未发货" }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">完成时间</span>
                  <span class="info-value">{{ selectedOrder.completedTime || "未完成" }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">取消时间</span>
                  <span class="info-value">{{ selectedOrder.cancelTime || "未取消" }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">支付方式</span>
                  <span class="info-value">{{ getPaymentMethodText(selectedOrder.paymentMethod) }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">物流单号</span>
                  <span class="info-value">{{ selectedOrder.trackingNo || "暂无" }}</span>
                </div>
              </div>
            </div>

            <!-- 金额信息 -->
            <div class="amount-section">
              <h3 class="section-title">金额信息</h3>
              <div class="amount-card">
                <div class="amount-item">
                  <span class="amount-label">商品单价</span>
                  <span class="amount-value"
                    >¥{{ Number(selectedOrder.productPrice || 0).toFixed(2) }}</span
                  >
                </div>
                <div class="amount-item">
                  <span class="amount-label">购买数量</span>
                  <span class="amount-value">{{ selectedOrder.quantity }}</span>
                </div>
                <div class="amount-item total">
                  <span class="amount-label">订单小计</span>
                  <span class="amount-value total"
                    >¥{{ Number(selectedOrder.subtotal || 0).toFixed(2) }}</span
                  >
                </div>
              </div>
            </div>

            <!-- 收货信息 -->
            <div class="shipping-section">
              <h3 class="section-title">收货信息</h3>
              <div class="shipping-card">
                <div class="info-row">
                  <span class="info-label">收货人</span>
                  <span class="info-value">{{ selectedOrder.shippingName }}</span>
                </div>
                <div class="info-row">
                  <span class="info-label">联系电话</span>
                  <span class="info-value">{{ selectedOrder.shippingPhone }}</span>
                </div>
                <div class="info-row">
                  <span class="info-label">收货地址</span>
                  <span class="info-value address">{{ selectedOrder.shippingAddress }}</span>
                </div>
                <div class="info-row">
                  <span class="info-label">订单备注</span>
                  <span class="info-value">{{ selectedOrder.remark || "无" }}</span>
                </div>
              </div>
            </div>

            <!-- 商品信息 -->
            <div class="products-section">
              <h3 class="section-title">商品信息</h3>
              <div class="product-info-card">
                <div class="product-info-row">
                  <span class="info-label">商品名称</span>
                  <span class="info-value">{{ selectedOrder.productName }}</span>
                </div>
                <div class="product-info-row">
                  <span class="info-label">商品SKU</span>
                  <span class="info-value">{{ selectedOrder.productSku }}</span>
                </div>
                <div class="product-info-row">
                  <span class="info-label">商品图片</span>
                  <span class="info-value">
                    <img 
                      :src="selectedOrder.productImage" 
                      :alt="selectedOrder.productName" 
                      class="product-image"
                      v-if="selectedOrder.productImage"
                    />
                    <span v-else>暂无图片</span>
                  </span>
                </div>
              </div>
            </div>
          </div>
        </el-dialog>

        <!-- 发货弹窗 -->
        <el-dialog
          v-model="shipDialogVisible"
          title="订单发货"
          width="500px"
          class="ship-modal"
          :close-on-click-modal="false"
        >
          <el-form :model="shipForm" label-width="100px">
            <el-form-item label="物流公司">
              <el-select v-model="shipForm.logisticsCompany" placeholder="请选择物流公司">
                <el-option label="顺丰速运" value="SF" />
                <el-option label="中通快递" value="ZT" />
                <el-option label="圆通快递" value="YT" />
                <el-option label="申通快递" value="ST" />
                <el-option label="韵达快递" value="YD" />
              </el-select>
            </el-form-item>
            <el-form-item label="物流单号">
              <el-input v-model="shipForm.trackingNumber" placeholder="请输入物流单号" />
            </el-form-item>
          </el-form>
          <template #footer>
            <span class="dialog-footer">
              <el-button @click="shipDialogVisible = false">取消</el-button>
              <el-button type="primary" @click="handleConfirmShip">确定发货</el-button>
            </span>
          </template>
        </el-dialog>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from "vue";
import { useRouter } from "vue-router";
import { Search, Refresh, Download, ShoppingCart } from "@element-plus/icons-vue";
import { ElMessage } from "element-plus";
import Sidebar from "../component/Sidebar.vue";
import merchantRequest from "@/utils/merchantRequest";
import { useMerchantInfoStore } from '@/stores/merchant';

const router = useRouter();

// Active menu state
const activeMenu = ref("orders");
const merchantStore = useMerchantInfoStore();

// Handle menu click
const handleMenuClick = (menu: string) => {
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

// 订单数据
const orders = ref<any[]>([]);
const total = ref(0);
const loading = ref(false);

// 搜索和筛选
const searchKeyword = ref("");
const statusFilter = ref("");
const dateRange = ref<[Date, Date] | null>(null);

// 分页
const pagination = ref({
  page: 1,
  pageSize: 10,
});

// 弹窗
const dialogVisible = ref(false);
const shipDialogVisible = ref(false);
const selectedOrder = ref<any>(null);

// 发货表单
const shipForm = ref({
  logisticsCompany: "",
  trackingNumber: "",
});

// 商家订单接口定义
interface MerchantOrder {
  orderInfoId: number;
  orderItemId: number;
  productId: number;
  productSku: string;
  productName: string;
  productPrice: number;
  quantity: number;
  subtotal: number;
  productImage: string;
  orderNo: string;
  userId: number;
  paymentMethod: number;
  paymentStatus: number;
  orderStatus: number;
  shippingAddress: string;
  shippingPhone: string;
  shippingName: string;
  trackingNo: string | null;
  remark: string;
  createTime: string;
  updateTime: string;
  paidTime: string | null;
  shippedTime: string | null;
  completedTime: string | null;
  cancelTime: string | null;
}

interface MerchantOrdersResponse {
  headers: Record<string, any>;
  body: MerchantOrder[];
  statusCodeValue: number;
  statusCode: string;
}

interface GetMerchantOrderListParams {
  merchantId?: number;
  productId?: number[];
  orderInfoId?: number[];
  orderNo?: string[];
  orderStatus?: number;
  paidTime?: string;
  pageNum?: number;
  pageSize?: number;
}

// 获取商家订单列表
const getOrders = async () => {
  loading.value = true;
  try {
    const params: GetMerchantOrderListParams = {
      pageNum: pagination.value.page,
      pageSize: pagination.value.pageSize,
    };

    // 过滤空值参数
    Object.keys(params).forEach(key => {
      if (params[key as keyof GetMerchantOrderListParams] === undefined || 
          params[key as keyof GetMerchantOrderListParams] === null ||
          (Array.isArray(params[key as keyof GetMerchantOrderListParams]) && 
           (params[key as keyof GetMerchantOrderListParams] as any[]).length === 0)) {
        delete params[key as keyof GetMerchantOrderListParams];
      }
    });

    const response = await merchantRequest.get<MerchantOrdersResponse>('/order/merchantOrderList', { params });
    
    console.log('订单接口响应数据:', response);
    const res = response as any;
    
    // 根据商家请求工具的响应拦截器，response已经是处理后的数据
    if (res && res.body) {
      orders.value = res.body;
      total.value = res.body.length;
      console.log('成功获取订单数据，数量:', res.body.length);
    } else {
      orders.value = [];
      total.value = 0;
      console.warn('订单接口返回数据格式异常:', response);
    }
  } catch (error) {
    console.error('获取商家订单列表失败:', error);
    ElMessage.error('获取商家订单列表失败');
    // 失败时使用空数组
    orders.value = [];
    total.value = 0;
  } finally {
    loading.value = false;
  }
};

// 搜索订单
const handleSearch = () => {
  ElMessage.success("搜索订单...");
  getOrders();
};

// 刷新订单列表
const handleRefresh = () => {
  getOrders();
};

// 导出订单
const handleExport = () => {
  ElMessage.info("导出订单功能开发中");
};

// 查看订单详情
const handleView = async (order: any) => {
  try {
    const response = await merchantRequest.get('/merchant/order/detail', {
      params: {
        orderNo: order.orderNo,
        productId: order.productId
      }
    }) as any;
    
    if (response && response.statusCode === 'OK' && response.body) {
      selectedOrder.value = response.body;
      
      // Handle the image mapping like in ordinary product fetch
      if (selectedOrder.value.productImage) {
         const imgBase = import.meta.env ? import.meta.env.VITE_IMG_BASE_URL : '';
         const imgUrl = selectedOrder.value.productImage;
         selectedOrder.value.productImage = imgUrl.startsWith('http') ? imgUrl : `${imgBase}${imgUrl}`;
      }
      
      dialogVisible.value = true;
    } else {
      ElMessage.error('获取订单详情失败');
    }
  } catch (error) {
    console.error('获取订单详情异常:', error);
    ElMessage.error('获取订单详情异常');
    
    // Fallback: use row data if fetching fails so the modal is optionally still usable
    selectedOrder.value = order;
    dialogVisible.value = true;
  }
};

// 处理发货
const handleShip = (order: any) => {
  selectedOrder.value = order;
  shipForm.value = {
    logisticsCompany: "",
    trackingNumber: "",
  };
  shipDialogVisible.value = true;
};

// 发货接口响应类型
interface ShipOrderResponse {
  headers: Record<string, any>;
  body: {
    id: number;
    orderNo: string;
    userId: number;
    addressId: number;
    totalAmount: number;
    actualAmount: number;
    discountAmount: number;
    paymentMethod: number;
    paymentStatus: number;
    orderStatus: number;
    shippingAddress: string;
    shippingPhone: string;
    shippingName: string;
    trackingNo: string;
    remark: string;
    createTime: string;
    updateTime: string;
    paidTime: string | null;
    shippedTime: string;
    completedTime: string | null;
    cancelTime: string | null;
  };
  statusCodeValue: number;
  statusCode: string;
}

// 确认发货
const handleConfirmShip = async () => {
  if (!shipForm.value.logisticsCompany || !shipForm.value.trackingNumber) {
    ElMessage.warning("请填写完整的发货信息");
    return;
  }

  if (!selectedOrder.value) {
    ElMessage.error("未选择订单");
    return;
  }

  try {
    const orderNo = selectedOrder.value.orderNo;
    const trackingNo = shipForm.value.trackingNumber;
    
    console.log('开始发货，订单号:', orderNo, '物流单号:', trackingNo);
    
    // 调用发货接口
    const response = await merchantRequest.post<ShipOrderResponse>('/order/ship', null, {
      params: {
        orderNo: orderNo,
        trackingNo: trackingNo
      }
    });
    
    console.log('发货接口响应:', response);
    const res = response as any;
    
    if (res && res.statusCode === 'OK') {
      ElMessage.success("发货成功");
      shipDialogVisible.value = false;
      
      // 刷新订单列表
      await getOrders();
    } else {
      ElMessage.error("发货失败：" + (res.message || '未知错误'));
    }
  } catch (error) {
    console.error('发货失败:', error);
    ElMessage.error("发货失败，请稍后重试");
  }
};

// 分页处理
const handleSizeChange = (size: number) => {
  pagination.value.pageSize = size;
  getOrders();
};

const handlePageChange = (page: number) => {
  pagination.value.page = page;
  getOrders();
};

// 获取订单状态标签类型
const getStatusTagType = (status: number) => {
  switch (status) {
    case 0:
      return "info";
    case 1:
      return "warning";
    case 2:
      return "primary";
    case 3:
      return "primary";
    case 4:
      return "success";
    case 5:
      return "danger";
    default:
      return undefined;
  }
};

// 获取订单状态文本
const getStatusText = (status: number) => {
  switch (status) {
    case 0:
      return "创建中";
    case 1:
      return "待付款";
    case 2:
      return "待发货";
    case 3:
      return "待收货";
    case 4:
      return "已完成";
    case 5:
      return "已取消";
    default:
      return "未知状态";
  }
};

// 获取支付状态标签类型
const getPaymentStatusTagType = (status: number) => {
  switch (status) {
    case 0:
      return "warning";
    case 1:
      return "success";
    case 2:
      return "danger";
    default:
      return undefined;
  }
};

// 获取支付状态文本
const getPaymentStatusText = (status: number) => {
  switch (status) {
    case 0:
      return "未支付";
    case 1:
      return "已支付";
    case 2:
      return "支付失败";
    default:
      return "未知状态";
  }
};

// 获取支付方式文本
const getPaymentMethodText = (method: number) => {
  switch (method) {
    case 1:
      return "微信支付";
    case 2:
      return "支付宝";
    case 3:
      return "银行卡";
    default:
      return "未知方式";
  }
};

// 生命周期
onMounted(() => {
  getOrders();
});
</script>

<style scoped lang="scss">
@import "../styles/Orders.scss";
</style>
