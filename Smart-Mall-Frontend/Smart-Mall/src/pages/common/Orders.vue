<template>
  <div class="orders-page">
    <!-- Page Header -->
    <header class="page-header">
      <div class="container">
        <div class="breadcrumb"><a href="/">Home</a> / <span>My Orders</span></div>
        <h1 class="page-title">My Orders</h1>
      </div>
    </header>

    <!-- Orders Content -->
    <main class="orders-content">
      <div class="container">
        <!-- Orders Filters -->
        <!-- <div class="orders-filters">
          <div class="filter-group">
            <label class="filter-label">Order Status</label>
            <el-select v-model="statusFilter" placeholder="Select order status">
              <el-option label="All" value="all" />
              <el-option label="Creating" value="creating" />
              <el-option label="Pending Payment" value="pending" />
              <el-option label="Processing" value="processing" />
              <el-option label="Shipped" value="shipped" />
              <el-option label="Completed" value="completed" />
              <el-option label="Cancelled" value="cancelled" />
              <el-option label="Refunding" value="refunding" />
              <el-option label="Refunded" value="refunded" />
              <el-option label="Refund Failed" value="refundFailed" />
              <el-option label="Payment Failed" value="failed" />
            </el-select>
          </div>

          <div class="filter-group">
            <label class="filter-label">Date Range</label>
            <el-date-picker
              v-model="dateRange"
              type="daterange"
              range-separator="to"
              start-placeholder="Start date"
              end-placeholder="End date"
            />
          </div>
        </div> -->

        <!-- Orders List -->
        <div class="orders-list">
          <div class="orders-header">
            <h2>All Orders</h2>
          </div>

          <!-- Loading State -->
          <div class="loading-orders" v-if="loading">
            <el-skeleton :rows="3" animated />
          </div>

          <!-- Empty Orders -->
          <div class="empty-orders" v-else-if="orders.length === 0">
            <el-icon size="80" color="#ccc"><ShoppingCart /></el-icon>
            <h3>No Orders Yet</h3>
            <p>You haven't placed any orders yet. Start shopping now!</p>
            <el-button type="primary" class="btn-gradient" @click="goToShop"
              >Go Shopping</el-button
            >
          </div>

          <!-- Orders Items -->
          <div class="orders-items" v-else>
            <div class="order-card" v-for="order in orders" :key="order.id">
              <div class="order-header">
                <div class="order-info">
                  <h3 class="order-number">Order #{{ order.orderNo }}</h3>
                  <p class="order-date">{{ order.date }}</p>
                </div>
                <div class="order-status" :class="`status-${order.status}`">
                  <span class="status-badge">{{ order.statusText }}</span>
                </div>
              </div>

              <div class="order-items">
                <div class="order-item" v-for="item in order.items" :key="item.id">
                  <img :src="item.image" :alt="item.name" class="item-image" />
                  <div class="item-info">
                    <h4 class="item-name">{{ item.name }}</h4>
                    <p class="item-quantity">Quantity: {{ item.quantity }}</p>
                    <p class="item-price">¥{{ item.price.toFixed(2) }}</p>
                  </div>
                  <!-- Shipping Information on the right -->
                  <div class="shipping-info">
                    <p><strong>Recipient:</strong> {{ order.shippingName }}</p>
                    <p><strong>Phone:</strong> {{ order.shippingPhone }}</p>
                    <p><strong>Address:</strong> {{ order.shippingAddress }}</p>
                    <p><strong>Paid Time:</strong> {{ order.paidTime }}</p>
                    <p v-if="order.remark"><strong>Remark:</strong> {{ order.remark }}</p>
                  </div>
                </div>
              </div>
              <div class="order-summary">
                <div class="summary-info">
                  <p class="total-items">Total {{ order.totalItems }} items</p>
                  <p class="total-price">Total: ¥{{ order.totalPrice.toFixed(2) }}</p>
                </div>
                <div class="order-actions">
                  <el-button
                    type="primary"
                    v-if="order.status === 'pending'"
                    class="btn-gradient"
                    @click="payOrder(order.orderNo)"
                    >Pay Now</el-button
                  >
                  <!-- <el-button type="info" plain v-if="order.status === 'processing'"
                    >Track Order</el-button
                  > -->
                  <el-button type="info" plain v-if="order.status === 'shipped' || order.trackingNo"
                    @click="trackOrder(order.orderNo)"
                    >Track Order</el-button
                  >
                  <el-button type="warning" plain v-if="['shipped','completed','processing'].includes(order.status)"
                    @click="requestRefund(order)"
                    >Request Refund</el-button
                  >
                  <el-button type="success" v-if="order.status === 'shipped'"
                    @click="confirmReceipt(order.orderNo)"
                    >Confirm Receipt</el-button
                  >
                  <!-- <el-button type="default" plain>View Details</el-button> -->
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- Pagination -->
        <div class="pagination" v-if="orders.length > 0">
          <el-pagination
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
            :current-page="currentPage"
            :page-sizes="[10, 20, 30, 40]"
            :page-size="pageSize"
            layout="total, sizes, prev, pager, next, jumper"
            :total="totalOrders"
          />
        </div>
      </div>
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from "vue";
import { ShoppingCart } from "@element-plus/icons-vue";
import request from "@/utils/request";
import { ElMessage, ElMessageBox } from "element-plus";
import { useRoute, useRouter } from "vue-router";
import { applyRefund } from "@/api/rma";

const statusFilter = ref("all");
const dateRange = ref<Date[] | null>(null);
const currentPage = ref(1);
const pageSize = ref(10);
const totalOrders = ref(0);
const loading = ref(false);
const route = useRoute();

// 订单接口响应类型
interface OrderRecord {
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
  trackingNo: string | null;
  remark: string;
  createTime: string;
  updateTime: string;
  paidTime: string | null;
  shippedTime: string | null;
  completedTime: string | null;
  cancelTime: string | null;
}

// 订单详情接口返回的单项类型
interface OrderDetailItem {
  id: number;
  productSku: string;
  productName: string;
  price: number;
  quantity: number;
  subtotal: number;
  productImage: string;
  createTime: string;
}

// 页面展示的订单项类型
interface OrderItem {
  id: number;
  name: string;
  image: string;
  quantity: number;
  price: number;
}

// 页面展示的订单类型
interface Order {
  id: number;
  orderNo: string;
  date: string;
  paidTime: string;
  status: string;
  statusText: string;
  totalItems: number;
  totalPrice: number;
  items: OrderItem[];
  shippingAddress: string;
  shippingPhone: string;
  shippingName: string;
  remark: string;
  trackingNo?: string | null;
}

const orders = ref<Order[]>([]);
const router = useRouter();
const paymentType = route.query.payment;

// 获取单个订单详情
const fetchOrderDetails = async (orderNo: string): Promise<OrderDetailItem[]> => {
  try {
    const response = await request.get("/order/details", {
      params: { orderNo: orderNo },
    });

    const res = response as any;
    if (res && res.body) {
      return res.body;
    }
    return [];
  } catch (error) {
    console.error(`获取订单 ${orderNo} 详情失败:`, error);
    return [];
  }
};

// 转换订单项数据
const transformOrderItems = (details: OrderDetailItem[]): OrderItem[] => {
  return details.map((item) => ({
    id: item.id,
    name: item.productName,
    image: import.meta.env.VITE_IMG_BASE_URL + item.productImage,
    quantity: item.quantity,
    price: item.price,
  }));
};

// 获取订单列表
const getOrderList = async () => {
  loading.value = true;
  try {
    const response: any = await request({
      url: "/order/list",
      method: "get",
      params: {
        page: currentPage.value,
        size: pageSize.value,
      },
    });

    // 解析列表数据
    let records: OrderRecord[] = [];
    let total = 0;

    if (response?.body?.records) {
      records = response.body.records;
      total = response.body.total;
    } else if (response?.records) {
      records = response.records;
      total = response.total;
    } else if (Array.isArray(response)) {
      records = response;
      total = response.length;
    }

    // 先转换基础订单信息（items 先留空）
    let transformedOrders = records.map((record) => transformOrder(record));
    orders.value = transformedOrders;
    totalOrders.value = total;

    // 列表渲染后，并发请求所有订单详情
    loading.value = true; // 保持 loading 状态，或者加个单独的详情 loading
    const detailPromises = transformedOrders.map((order) =>
      fetchOrderDetails(order.orderNo)
    );

    const allDetails = await Promise.all(detailPromises);

    // 将详情数据填充回订单列表
    orders.value = transformedOrders.map((order, index) => {
      const realItems = transformOrderItems(allDetails[index] || []);
      return {
        ...order,
        items: realItems,
        totalItems: realItems.length,
        // 重新计算总价
        // totalPrice: realItems.reduce((sum, item) => sum + item.price * item.quantity, 0)
      };
    });
  } catch (error) {
    console.error("获取订单列表失败:", error);
    ElMessage.error("Failed to fetch orders");
  } finally {
    loading.value = false;
  }
};

// 转换订单状态
const getOrderStatus = (orderStatus: number, paymentStatus: number) => {
  // 未支付 / 支付失败 优先显示
  if (paymentStatus === 0) return { status: "pending", statusText: "Pending Payment" };
  if (paymentStatus === 2) return { status: "failed", statusText: "Payment Failed" };

  const statusMap: Record<number, { status: string; statusText: string }> = {
    0: { status: "creating", statusText: "Creating" }, // 创建中
    1: { status: "pending", statusText: "Pending Payment" }, // 待付款
    2: { status: "processing", statusText: "Processing" }, // 待发货
    3: { status: "shipped", statusText: "Shipped" }, // 待收货
    4: { status: "completed", statusText: "Completed" }, // 已完成
    5: { status: "cancelled", statusText: "Cancelled" }, // 已取消
    6: { status: "refunding", statusText: "Refunding" }, // 退款中
    7: { status: "refunded", statusText: "Refunded" }, // 已退款
    8: { status: "refundFailed", statusText: "Refund Failed" }, // 退款失败
  };
  return statusMap[orderStatus] || { status: "unknown", statusText: "Unknown Status" };
};

// 转换订单基础数据
const transformOrder = (record: OrderRecord): Order => {
  const statusInfo = getOrderStatus(record.orderStatus, record.paymentStatus);

  const formatDate = (dateStr: string | null) => {
    if (!dateStr) return "N/A";
    return new Date(dateStr).toLocaleString("zh-CN", {
      year: "numeric",
      month: "2-digit",
      day: "2-digit",
      hour: "2-digit",
      minute: "2-digit",
    });
  };

  return {
    id: record.id,
    orderNo: record.orderNo,
    date: formatDate(record.createTime),
    paidTime: formatDate(record.paidTime),
    status: statusInfo.status,
    statusText: statusInfo.statusText,
    totalItems: 0, // 先占位，详情回来后更新
    totalPrice: record.actualAmount,
    items: [], // 先空数组
    shippingAddress: record.shippingAddress,
    shippingPhone: record.shippingPhone,
    shippingName: record.shippingName,
    remark: record.remark,
    trackingNo: record.trackingNo,
  };
};

const payOrder = async (orderNo: string) => {
  const payMethod = transformPayMethod(paymentType as string);
  console.log("支付方式：", payMethod);
  try {
    const response = await request.post(
      "/order/pay",
      { paymentMethod: payMethod },
      {
        params: {
          orderNo: orderNo,
        },
      }
    );

    console.log("订单支付响应：", response);
    ElMessage.success("订单支付成功");
    setTimeout(() => {
      window.location.reload();
    }, 1000);
  } catch (error) {
    console.log("订单支付失败:", error);
  }
};

const transformPayMethod = (paymentType: string) => {
  switch (paymentType) {
    case "credit_card":
      return 1;
    case "paypal":
      return 2;
    case "apple_pay":
      return 2;
    default:
      return 1;
  }
};

// 确认收货接口响应类型
interface ConfirmReceiptResponse {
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
    completedTime: string;
    cancelTime: string | null;
  };
  statusCodeValue: number;
  statusCode: string;
}

// 确认收货
const confirmReceipt = async (orderNo: string) => {
  try {
    console.log("确认收货，订单号:", orderNo);
    
    // 调用确认收货接口
    const response = await request.put<ConfirmReceiptResponse>('/order/confirmReceipt', null, {
      params: {
        orderNo: orderNo
      }
    });

    console.log("确认收货接口响应:", response);
    const res = response as any;

    if (res && res.statusCodeValue === 200) {
      ElMessage.success("确认收货成功！");
      
      // 刷新订单列表
      setTimeout(() => {
        getOrderList();
      }, 1000);
    } else {
      ElMessage.error("确认收货失败，请重试");
    }
  } catch (error: any) {
    console.error("确认收货失败:", error);
    
    if (error.response && error.response.data) {
      ElMessage.error(`确认收货失败: ${error.response.data.message || '服务器错误'}`);
    } else {
      ElMessage.error("确认收货失败，请检查网络连接");
    }
  }
};

const handleSizeChange = (val: number) => {
  pageSize.value = val;
  getOrderList();
};

const handleCurrentChange = (val: number) => {
  currentPage.value = val;
  getOrderList();
};

const goToShop = () => {
  window.location.href = "/shop";
};

const trackOrder = (orderNo: string) => {
  router.push(`/orders/${orderNo}/tracking`);
};

const requestRefund = async (order: Order) => {
  try {
    const { value: reason } = await ElMessageBox.prompt("Refund reason", "Request Refund", {
      confirmButtonText: "Submit",
      cancelButtonText: "Cancel",
    });
    if (!reason) return;
    await applyRefund(order.orderNo, order.totalPrice, reason);
    ElMessage.success("Refund request submitted");
    getOrderList();
  } catch (e) {
    /* cancelled or error */
  }
};

// 页面加载时获取订单列表
onMounted(() => {
  getOrderList();
});
</script>

<style scoped lang="scss" src="@/pages/styles/Orders.scss"></style>
