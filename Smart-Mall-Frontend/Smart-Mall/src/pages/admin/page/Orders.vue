<template>
  <div class="admin-orders">
    <!-- 管理员导航栏 -->
    <AdminNavbar />

    <!-- 页面内容 -->
    <div class="orders-content">
      <!-- 页面标题 -->
      <div class="orders-header">
        <h1 class="header-title">订单管理</h1>
        <p class="header-subtitle">管理所有订单信息，包括查看、编辑和处理订单</p>
      </div>

      <!-- 工具栏 -->
      <div class="orders-toolbar">
        <div class="toolbar-left">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索订单号"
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
            <el-option label="创建中" value="creating" />
            <el-option label="待付款" value="pending" />
            <el-option label="待发货" value="processing" />
            <el-option label="待收货" value="shipped" />
            <el-option label="已完成" value="completed" />
            <el-option label="已取消" value="cancelled" />
            <el-option label="退款中" value="refunding" />
            <el-option label="已退款" value="refunded" />
            <el-option label="退款失败" value="refundFailed" />
            <el-option label="支付失败" value="failed" />
          </el-select>

          <!-- <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            class="date-filter"
            style="width: 220px"
            size="default"
          /> -->
        </div>

        <div class="toolbar-right">
          <el-button
            type="info"
            :icon="Refresh"
            @click="handleRefresh"
            :loading="loading"
          >
            刷新
          </el-button>
          <el-button type="primary" :icon="Download" @click="handleExport">
            导出订单
          </el-button>
        </div>
      </div>

      <!-- 订单列表 -->
      <div class="orders-table" v-loading="loading">
        <el-table
          v-if="orders.length > 0"
          :data="orders"
          stripe
          style="width: 100%"
          v-loading="loading"
          :loading="loading"
        >
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="orderNo" label="订单号" width="180" />
          <el-table-column prop="userId" label="用户ID" width="120" />
          <el-table-column prop="totalAmount" label="订单金额" width="120">
            <template #default="{ row }">
              <span class="amount-text">¥{{ row.totalAmount.toFixed(2) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="payStatus" label="支付状态" width="120">
            <template #default="{ row }">
              <el-tag
                :type="getPaymentStatusTagType(row.payStatus)"
                effect="plain"
                class="status-badge"
              >
                {{ getPaymentStatusText(row.payStatus) }}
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
          <el-table-column
            prop="shippingAddress"
            label="收货地址"
            width="200"
            show-overflow-tooltip
          />
          <el-table-column prop="receiverName" label="收货人" width="120" />
          <el-table-column prop="receiverPhone" label="联系电话" width="120" />
          <el-table-column prop="paidTime" label="支付时间" width="180" />
          <el-table-column prop="createTime" label="下单时间" width="180" />
          <el-table-column prop="updateTime" label="更新时间" width="180" />

          <el-table-column fixed="right" class-name="order-actions-cell" width="200">
            <template #default="{ row }">
              <el-button type="primary" size="small" @click="handleView(row)">
                查看
              </el-button>
              <!-- <el-button type="success" size="small" @click="handleShip(row)" v-if="row.orderStatus === 2">
                发货
              </el-button> -->
              <el-button
                type="danger"
                size="small"
                @click="handleCancel(row)"
                v-if="row.orderStatus === 1"
              >
                取消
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
                  :type="getPaymentStatusTagType(selectedOrder.payStatus)"
                  effect="plain"
                  class="status-badge"
                >
                  {{ getPaymentStatusText(selectedOrder.payStatus) }}
                </el-tag>
              </div>
              <div class="status-item">
                <div class="status-label">订单号</div>
                <div class="status-value">{{ selectedOrder.orderNo }}</div>
              </div>
              <div class="status-item">
                <div class="status-label">用户ID</div>
                <div class="status-value">{{ selectedOrder.userId }}</div>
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
            </div>
          </div>

          <!-- 金额信息 -->
          <div class="amount-section">
            <h3 class="section-title">金额信息</h3>
            <div class="amount-card">
              <div class="amount-item total">
                <span class="amount-label">订单金额</span>
                <span class="amount-value total"
                  >¥{{ selectedOrder.totalAmount.toFixed(2) }}</span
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
                <span class="info-value">{{ selectedOrder.receiverName }}</span>
              </div>
              <div class="info-row">
                <span class="info-label">联系电话</span>
                <span class="info-value">{{ selectedOrder.receiverPhone }}</span>
              </div>
              <div class="info-row">
                <span class="info-label">收货地址</span>
                <span class="info-value address">{{
                  selectedOrder.shippingAddress
                }}</span>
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

      <!-- 导出条件弹窗 -->
      <el-dialog
        v-model="exportDialogVisible"
        title="导出订单"
        width="640px"
        :close-on-click-modal="false"
      >
        <el-form :model="exportForm" label-width="110px" class="export-form">
          <el-form-item label="订单号">
            <el-input v-model="exportForm.orderNo" placeholder="支持模糊搜索" clearable />
          </el-form-item>

          <el-form-item label="用户ID">
            <el-input-number v-model="exportForm.userId" :min="1" :controls="false" style="width: 100%" />
          </el-form-item>

          <el-form-item label="商品ID列表">
            <el-input
              v-model="exportForm.productIdsText"
              placeholder="多个ID用英文逗号分隔，如 1,2,3"
              clearable
            />
          </el-form-item>

          <el-form-item label="订单状态">
            <el-select v-model="exportForm.orderStatus" clearable placeholder="请选择订单状态" style="width: 100%">
              <el-option label="创建中" :value="0" />
              <el-option label="待付款" :value="1" />
              <el-option label="待发货" :value="2" />
              <el-option label="待收货" :value="3" />
              <el-option label="已完成" :value="4" />
              <el-option label="已取消" :value="5" />
              <el-option label="退款中" :value="6" />
              <el-option label="已退款" :value="7" />
              <el-option label="退款失败" :value="8" />
            </el-select>
          </el-form-item>

          <el-form-item label="支付状态">
            <el-select v-model="exportForm.payStatus" clearable placeholder="请选择支付状态" style="width: 100%">
              <el-option label="未支付" :value="0" />
              <el-option label="已支付" :value="1" />
              <el-option label="支付失败" :value="2" />
            </el-select>
          </el-form-item>

          <el-form-item label="支付时间范围">
            <el-date-picker
              v-model="exportForm.paidTimeRange"
              type="datetimerange"
              range-separator="至"
              start-placeholder="支付开始时间"
              end-placeholder="支付结束时间"
              value-format="YYYY-MM-DD HH:mm:ss"
              style="width: 100%"
            />
          </el-form-item>

          <el-form-item label="创建时间范围">
            <el-date-picker
              v-model="exportForm.createTimeRange"
              type="datetimerange"
              range-separator="至"
              start-placeholder="创建开始时间"
              end-placeholder="创建结束时间"
              value-format="YYYY-MM-DD HH:mm:ss"
              style="width: 100%"
            />
          </el-form-item>
        </el-form>

        <template #footer>
          <span class="dialog-footer">
            <el-button @click="exportDialogVisible = false">取消</el-button>
            <el-button type="primary" :loading="exportLoading" @click="confirmExport">确认导出</el-button>
          </span>
        </template>
      </el-dialog>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from "vue";
import { Search, Refresh, Download, ShoppingCart } from "@element-plus/icons-vue";
import { ElMessage } from "element-plus";
import axios from "axios";
import AdminNavbar from "../component/AdminNavbar.vue";
import adminRequest from "../../../admin/utils/request";

// 接口定义
interface Order {
  id: number;
  orderNo: string;
  userId: number;
  totalAmount: number;
  orderStatus: number;
  payStatus: number;
  paidTime: string | null;
  createTime: string;
  updateTime: string;
  shippingAddress: string;
  receiverName: string;
  receiverPhone: string;
}

interface OrdersResponse {
  records: Order[];
  total: number;
  size: number;
  current: number;
  pages: number;
}

interface GetOrderListParams {
  productId?: number[];
  orderInfoId?: number[];
  orderNo?: string[];
  orderStatus?: number;
  paidTime?: string;
  pageNum?: number;
  pageSize?: number;
}

// 订单数据
const orders = ref<Order[]>([]);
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
const exportDialogVisible = ref(false);
const exportLoading = ref(false);

const exportForm = ref<{
  productIdsText: string;
  orderNo: string;
  userId?: number;
  orderStatus?: number;
  payStatus?: number;
  paidTimeRange: string[];
  createTimeRange: string[];
}>({
  productIdsText: "",
  orderNo: "",
  userId: undefined,
  orderStatus: undefined,
  payStatus: undefined,
  paidTimeRange: [],
  createTimeRange: [],
});

// 发货表单
const shipForm = ref({
  logisticsCompany: "",
  trackingNumber: "",
});

// 获取订单列表
const getOrders = async (params?: GetOrderListParams) => {
  loading.value = true;

  try {
    // 构建请求参数
    const requestParams: GetOrderListParams = {
      pageNum: pagination.value.page,
      pageSize: pagination.value.pageSize,
      ...params,
    };

    // 处理搜索关键词
    if (searchKeyword.value.trim()) {
      requestParams.orderNo = [searchKeyword.value.trim()];
    }

    // 处理订单状态筛选
    if (statusFilter.value) {
      const statusMap: Record<string, number> = {
        creating: 0, // 创建中
        pending: 1, // 待付款
        processing: 2, // 待发货
        shipped: 3, // 待收货
        completed: 4, // 已完成
        cancelled: 5, // 已取消
        refunding: 6, // 退款中
        refunded: 7, // 已退款
        refundFailed: 8, // 退款失败
        failed: 6, // 支付失败
      };
      requestParams.orderStatus = statusMap[statusFilter.value];
    }

    // 处理日期范围筛选
    if (dateRange.value && dateRange.value.length === 2) {
      const [startDate, endDate] = dateRange.value;
      requestParams.paidTime = `${startDate.toISOString().split("T")[0]}T00:00:00,${
        endDate.toISOString().split("T")[0]
      }T23:59:59`;
    }

    // 调用后端API
    const response = (await adminRequest.get("/order/adminOrderList", {
      params: requestParams,
    })) as OrdersResponse;

    // 处理响应数据
    orders.value = response.records;
    total.value = response.total;
  } catch (error) {
    console.error("获取订单列表失败:", error);
    ElMessage.error("获取订单列表失败，请重试");
  } finally {
    loading.value = false;
  }
};

// 搜索订单
const handleSearch = () => {
  pagination.value.page = 1;
  getOrders();
};

// 刷新订单列表
const handleRefresh = () => {
  getOrders();
};

// 导出订单
const handleExport = () => {
  exportDialogVisible.value = true;
};

const decodeFileName = (contentDisposition: string | undefined) => {
  if (!contentDisposition) return `订单导出_${Date.now()}.xlsx`;

  const filenameStarMatch = contentDisposition.match(/filename\*=utf-8''([^;]+)/i);
  if (filenameStarMatch?.[1]) {
    try {
      return decodeURIComponent(filenameStarMatch[1]);
    } catch {
      return filenameStarMatch[1];
    }
  }

  const filenameMatch = contentDisposition.match(/filename=\"?([^\";]+)\"?/i);
  if (filenameMatch?.[1]) return filenameMatch[1];

  return `订单导出_${Date.now()}.xlsx`;
};

const confirmExport = async () => {
  exportLoading.value = true;
  try {
    const token = localStorage.getItem("adminToken");
    const query = new URLSearchParams();

    const orderNo = exportForm.value.orderNo.trim();
    if (orderNo) query.append("orderNo", orderNo);

    if (exportForm.value.userId) query.append("userId", String(exportForm.value.userId));

    if (typeof exportForm.value.orderStatus === "number") {
      query.append("orderStatus", String(exportForm.value.orderStatus));
    }

    if (typeof exportForm.value.payStatus === "number") {
      query.append("payStatus", String(exportForm.value.payStatus));
    }

    const productIds = exportForm.value.productIdsText
      .split(",")
      .map((id) => Number(id.trim()))
      .filter((id) => Number.isFinite(id) && id > 0);

    productIds.forEach((id) => query.append("productId", String(id)));

    if (exportForm.value.paidTimeRange.length === 2) {
      query.append("paidTimeStart", exportForm.value.paidTimeRange[0] || "");
      query.append("paidTimeEnd", exportForm.value.paidTimeRange[1] || "");
    }

    if (exportForm.value.createTimeRange.length === 2) {
      query.append("createTimeStart", exportForm.value.createTimeRange[0] || "");
      query.append("createTimeEnd", exportForm.value.createTimeRange[1] || "");
    }

    const response = await axios.get(
      `${import.meta.env.VITE_API_BASE_URL}/order/adminOrderExport/xlsx`,
      {
        params: query,
        responseType: "blob",
        headers: token
          ? {
              Authorization: `Bearer ${token}`,
            }
          : undefined,
      }
    );

    const fileName = decodeFileName(response.headers["content-disposition"]);
    const blob = new Blob([
      response.data,
    ], {
      type: "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
    });

    const downloadUrl = window.URL.createObjectURL(blob);
    const link = document.createElement("a");
    link.href = downloadUrl;
    link.download = fileName;
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    window.URL.revokeObjectURL(downloadUrl);

    ElMessage.success("导出成功");
    exportDialogVisible.value = false;
  } catch (error) {
    console.error("导出订单失败:", error);
    ElMessage.error("导出失败，请稍后重试");
  } finally {
    exportLoading.value = false;
  }
};

// 查看订单详情
const handleView = (order: any) => {
  selectedOrder.value = order;
  dialogVisible.value = true;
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

// 确认发货
const handleConfirmShip = () => {
  // 模拟发货逻辑
  if (shipForm.value.logisticsCompany && shipForm.value.trackingNumber) {
    alert("发货成功");
    shipDialogVisible.value = false;
    getOrders();
  } else {
    alert("请填写完整的发货信息");
  }
};

// 取消订单
const handleCancel = (order: any) => {
  // 模拟取消订单逻辑
  if (confirm("确定要取消该订单吗？")) {
    alert("订单已取消");
    getOrders();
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
    case 6:
      return "warning";
    case 7:
      return "danger";
    case 8:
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
    case 6:
      return "退款中";
    case 7:
      return "已退款";
    case 8:
      return "退款失败";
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

// 生命周期
onMounted(() => {
  getOrders();
});
</script>

<style scoped lang="scss">
@import "../styles/orders.scss";
</style>
