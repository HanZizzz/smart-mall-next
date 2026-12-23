<template>
  <div class="checkout-page">
    <!-- 顶部欢迎条 -->
    <TopBar />

    <!-- 导航栏组件 -->
    <NavBar />

    <!-- 页面标题 -->
    <section class="page-header">
      <div class="container">
        <h1 class="page-title">Checkout</h1>
        <div class="breadcrumb">
          <a href="/">Home</a> / <a href="/shoppingCart">Shopping Cart</a> / Checkout
        </div>
      </div>
    </section>

    <!-- 结账内容 -->
    <section class="checkout-content">
      <div class="container">
        <el-row :gutter="40">
          <!-- 左侧：配送地址和支付方式 -->
          <el-col :span="16" :xs="24" :sm="24" :md="16">
            <!-- 配送地址 -->
            <div class="checkout-section">
              <h2 class="section-title">
                <el-icon><Location /></el-icon>
                Shipping Address
              </h2>

              <div v-if="addressList.length > 0" class="address-list">
                <el-radio-group v-model="selectedAddressId" class="address-radio-group">
                  <div
                    v-for="address in addressList"
                    :key="address.id"
                    class="address-card"
                    :class="{ active: selectedAddressId === address.id }"
                  >
                    <el-radio :label="address.id" class="address-radio">
                      <div class="address-info">
                        <div class="address-header">
                          <span class="recipient-name">{{ address.recipient }}</span>
                          <span class="recipient-phone">{{ address.phone }}</span>
                          <el-tag
                            v-if="address.asDefault === 1"
                            type="danger"
                            size="small"
                            >Default</el-tag
                          >
                        </div>
                        <div class="address-detail">
                          {{ address.province }} {{ address.city }}
                          {{ address.district }} {{ address.detailAddress }}
                        </div>
                      </div>
                    </el-radio>
                  </div>
                </el-radio-group>
              </div>

              <div v-else class="empty-address">
                <el-icon :size="60" color="#ee9ca7"><Location /></el-icon>
                <p>No address found. Please add a new address.</p>
              </div>

              <el-button
                type="primary"
                plain
                class="add-address-btn"
                @click="showAddressDialog = true"
              >
                <el-icon><Plus /></el-icon>
                Add New Address
              </el-button>
            </div>

            <!-- 支付方式 -->
            <div class="checkout-section">
              <h2 class="section-title">
                <el-icon><CreditCard /></el-icon>
                Payment Method
              </h2>

              <div class="payment-methods">
                <el-radio-group
                  v-model="selectedPaymentMethod"
                  class="payment-radio-group"
                >
                  <div
                    class="payment-card"
                    :class="{ active: selectedPaymentMethod === 'credit_card' }"
                  >
                    <el-radio label="credit_card" class="payment-radio">
                      <div class="payment-info">
                        <el-icon :size="32" color="#ee9ca7"><CreditCard /></el-icon>
                        <div class="payment-details">
                          <h4>Credit Card</h4>
                          <p>Pay with Visa, MasterCard, or American Express</p>
                        </div>
                      </div>
                    </el-radio>
                  </div>

                  <div
                    class="payment-card"
                    :class="{ active: selectedPaymentMethod === 'paypal' }"
                  >
                    <el-radio label="paypal" class="payment-radio">
                      <div class="payment-info">
                        <el-icon :size="32" color="#ee9ca7"><Wallet /></el-icon>
                        <div class="payment-details">
                          <h4>PayPal</h4>
                          <p>Fast and secure online payments</p>
                        </div>
                      </div>
                    </el-radio>
                  </div>

                  <div
                    class="payment-card"
                    :class="{ active: selectedPaymentMethod === 'apple_pay' }"
                  >
                    <el-radio label="apple_pay" class="payment-radio">
                      <div class="payment-info">
                        <el-icon :size="32" color="#ee9ca7"><Phone /></el-icon>
                        <div class="payment-details">
                          <h4>Apple Pay</h4>
                          <p>Pay with your Apple devices</p>
                        </div>
                      </div>
                    </el-radio>
                  </div>
                </el-radio-group>
              </div>
            </div>
          </el-col>

          <!-- 右侧：订单摘要 -->
          <el-col :span="8" :xs="24" :sm="24" :md="8">
            <!-- 营销活动 -->
            <div v-if="checkoutActivity" class="order-summary activity-summary">
              <h2 class="summary-title">Promotion</h2>
              <p class="activity-checkout-line">
                <el-tag size="small" type="warning">{{ checkoutActivityLabel }}</el-tag>
                {{ checkoutActivity.name }}
              </p>
              <p v-if="checkoutGroupNo" class="activity-checkout-line">
                团号：{{ checkoutGroupNo }}
              </p>
              <p class="coupon-hint">秒杀价、满减、拼团优惠以服务端结算为准</p>
              <el-button text type="info" size="small" @click="clearCheckoutActivity">
                取消活动
              </el-button>
            </div>

            <!-- 优惠券 -->
            <div class="order-summary">
              <h2 class="summary-title">Coupon</h2>
              <div class="coupon-row">
                <el-input
                  v-model="couponCode"
                  placeholder="Coupon code (e.g. SAVE10)"
                  clearable
                />
                <el-button type="primary" plain @click="applyCoupon">Apply</el-button>
              </div>
              <p v-if="couponApplied" class="coupon-hint">
                {{ couponName }} — discount ${{ discount.toFixed(2) }}
              </p>
            </div>

            <!-- 订单备注 -->
            <div class="order-summary">
              <h2 class="summary-title">Order Remark</h2>
              <el-input
                v-model="orderRemark"
                type="textarea"
                :rows="3"
                placeholder="Please enter your order remarks (e.g. delivery requirements, gift messages)"
                maxlength="100"
                show-word-limit
                class="remark-input"
              />
            </div>

            <!-- 订单摘要 -->
            <div class="order-summary">
              <h2 class="summary-title">Order Summary</h2>

              <!-- 商品列表 -->
              <div class="summary-items">
                <div
                  v-for="item in selectedCartItems"
                  :key="item.id"
                  class="summary-item"
                >
                  <div class="item-image">
                    <img :src="item.image" :alt="item.name" />
                  </div>
                  <div class="item-info">
                    <h4 class="item-name">{{ item.name }}</h4>
                    <div class="item-quantity">Qty: {{ item.quantity }}</div>
                  </div>
                  <div class="item-price">
                    ${{ (item.price * item.quantity).toFixed(2) }}
                  </div>
                </div>
              </div>

              <!-- 价格明细 -->
              <div class="summary-price">
                <div class="price-row">
                  <span>Subtotal</span>
                  <span>${{ subtotal.toFixed(2) }}</span>
                </div>
                <div v-if="discount > 0" class="price-row discount">
                  <span>Coupon</span>
                  <span>-${{ discount.toFixed(2) }}</span>
                </div>
                <div class="price-row">
                  <span>Shipping</span>
                  <span>{{ shipping === 0 ? "Free" : "$" + shipping.toFixed(2) }}</span>
                </div>
                <div class="price-row">
                  <span>Tax (10%)</span>
                  <span>${{ tax.toFixed(2) }}</span>
                </div>
                <div class="price-divider"></div>
                <div class="price-row total">
                  <span>Total</span>
                  <span class="total-price">${{ total.toFixed(2) }}</span>
                </div>
              </div>

              <!-- 下单按钮 -->
              <el-button
                type="primary"
                size="large"
                class="place-order-btn"
                :disabled="!canPlaceOrder"
                @click="placeOrder"
              >
                Place Order
              </el-button>

              <!-- 安全支付提示 -->
              <div class="secure-payment">
                <el-icon><Lock /></el-icon>
                <span>Secure payment powered by SSL encryption</span>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>
    </section>

    <!-- 添加地址弹窗 -->
    <el-dialog
      v-model="showAddressDialog"
      title="Add New Address"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form :model="addAddressForm" label-width="100px">
        <el-form-item label="Recipient">
          <el-input
            v-model="addAddressForm.recipient"
            placeholder="Enter recipient name"
          />
        </el-form-item>
        <el-form-item label="Phone">
          <el-input v-model="addAddressForm.phone" placeholder="Enter phone number" />
        </el-form-item>
        <el-form-item label="Province">
          <el-input v-model="addAddressForm.province" placeholder="Enter province" />
        </el-form-item>
        <el-form-item label="City">
          <el-input v-model="addAddressForm.city" placeholder="Enter city" />
        </el-form-item>
        <el-form-item label="District">
          <el-input v-model="addAddressForm.district" placeholder="Enter district" />
        </el-form-item>
        <el-form-item label="Address">
          <el-input
            v-model="addAddressForm.detailAddress"
            type="textarea"
            :rows="2"
            placeholder="Enter detailed address"
          />
        </el-form-item>
        <el-form-item label="Default">
          <el-checkbox
            :model-value="addAddressForm.asDefault === 1"
            @update:model-value="(val: any) => (addAddressForm.asDefault = val ? 1 : 0)"
            >Set as default address</el-checkbox
          >
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddressDialog = false">Cancel</el-button>
        <el-button type="primary" @click="addAddress">Save</el-button>
      </template>
    </el-dialog>

    <!-- 页脚 -->
    <Footer />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from "vue";
import { useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import TopBar from "@/components/TopBar.vue";
import NavBar from "@/components/NavBar.vue";
import Footer from "@/components/Footer.vue";
import { Location, CreditCard, Wallet, Phone, Lock, Plus } from "@element-plus/icons-vue";
import request from "@/utils/request";
import { activityTypeLabel, type ActivityVo } from "@/api/activity";

const router = useRouter();

const CHECKOUT_ACTIVITY_KEY = "checkout_activityId";
const CHECKOUT_GROUP_KEY = "checkout_groupNo";

// 地址接口
interface Address {
  id: number;
  recipient: string;
  phone: string;
  province: string;
  city: string;
  district: string;
  detailAddress: string;
  asDefault: number;
}

// 购物车商品接口
interface CartItem {
  id: number;
  name: string;
  image: string;
  price: number;
  quantity: number;
  selected: number | boolean;
}

// 地址列表
const addressList = ref<Address[]>([]);
const selectedAddressId = ref<number>(0);

// 购物车商品
const cartItems = ref<CartItem[]>([]);

// 支付方式
const selectedPaymentMethod = ref("credit_card");

// 订单备注
const orderRemark = ref("");

// 优惠券
const couponCode = ref("");
const couponApplied = ref(false);
const discount = ref(0);
const selectedUserCouponId = ref<number | null>(null);
const couponName = ref("");

const checkoutActivityId = ref<number | null>(null);
const checkoutGroupNo = ref("");
const checkoutActivity = ref<ActivityVo | null>(null);

const checkoutActivityLabel = computed(() =>
  checkoutActivity.value
    ? activityTypeLabel(checkoutActivity.value.activityType)
    : ""
);

const loadCheckoutActivity = async () => {
  const savedId = sessionStorage.getItem(CHECKOUT_ACTIVITY_KEY);
  if (!savedId) {
    checkoutActivityId.value = null;
    checkoutActivity.value = null;
    checkoutGroupNo.value = "";
    return;
  }
  checkoutActivityId.value = Number(savedId);
  checkoutGroupNo.value = sessionStorage.getItem(CHECKOUT_GROUP_KEY) || "";
  try {
    const res = (await request({
      url: "/activity/list",
      method: "get",
    })) as { body?: ActivityVo[] };
    const list = Array.isArray(res.body) ? res.body : [];
    checkoutActivity.value =
      list.find((a) => a.id === checkoutActivityId.value) ?? null;
  } catch {
    checkoutActivity.value = null;
  }
};

const clearCheckoutActivity = () => {
  sessionStorage.removeItem(CHECKOUT_ACTIVITY_KEY);
  sessionStorage.removeItem(CHECKOUT_GROUP_KEY);
  checkoutActivityId.value = null;
  checkoutGroupNo.value = "";
  checkoutActivity.value = null;
};

// 添加地址弹窗
const showAddressDialog = ref(false);
const addAddressForm = ref({
  recipient: "",
  phone: "",
  province: "",
  city: "",
  district: "",
  detailAddress: "",
  asDefault: 0,
});

// 获取地址列表
const getAddressList = () => {
  request({
    url: "/user/address/list",
    method: "get",
  })
    .then((response: any) => {
      if (response && response.body) {
        addressList.value = response.body;
        // 自动选择默认地址
        const defaultAddress = addressList.value.find((addr) => addr.asDefault === 1);
        if (defaultAddress) {
          selectedAddressId.value = defaultAddress.id;
        } else if (addressList.value.length > 0 && addressList.value[0]) {
          selectedAddressId.value = addressList.value[0].id;
        }
      }
    })
    .catch((error: any) => {
      console.error("获取地址列表失败:", error);
    });
};

// 获取购物车列表
const getCartList = () => {
  request({
    url: "/cart/my-list",
    method: "get",
  })
    .then((response: any) => {
      if (response && response.body) {
        cartItems.value = response.body.map((item: any) => ({
          ...item,
          name: item.productName,
          image: item.productImage
            ? import.meta.env.VITE_IMG_BASE_URL + item.productImage
            : item.productImage,
        }));
        restoreSavedCoupon();
      }
    })
    .catch((error: any) => {
      console.error("获取购物车列表失败:", error);
    });
};

const restoreSavedCoupon = () => {
  const saved = sessionStorage.getItem("checkout_userCouponId");
  if (!saved || subtotal.value <= 0) {
    return;
  }
  selectedUserCouponId.value = Number(saved);
  request({
    url: "/coupon/preview",
    method: "post",
    data: {
      userCouponId: selectedUserCouponId.value,
      orderAmount: subtotal.value,
    },
  })
    .then((response: any) => {
      const body = response?.body;
      if (body) {
        discount.value = Number(body.discountAmount) || 0;
        couponName.value = body.couponName || "";
        couponCode.value = body.couponCode || "";
        couponApplied.value = true;
      }
    })
    .catch(() => {
      sessionStorage.removeItem("checkout_userCouponId");
      selectedUserCouponId.value = null;
    });
};

// 添加新地址
const addAddress = () => {
  if (!addAddressForm.value.recipient || !addAddressForm.value.phone) {
    ElMessage.error("Please fill in recipient name and phone number");
    return;
  }

  request({
    url: "/user/address",
    method: "post",
    data: addAddressForm.value,
  })
    .then((response: any) => {
      if (
        response &&
        (response.statusCode === "OK" || response.statusCodeValue === 200)
      ) {
        ElMessage.success("Address added successfully");
        showAddressDialog.value = false;
        // 重置表单
        addAddressForm.value = {
          recipient: "",
          phone: "",
          province: "",
          city: "",
          district: "",
          detailAddress: "",
          asDefault: 0,
        };
        // 重新获取地址列表
        getAddressList();
      } else {
        ElMessage.error("Failed to add address");
      }
    })
    .catch((error: any) => {
      console.error("添加地址失败:", error);
      ElMessage.error("Failed to add address");
    });
};

// 选中的购物车商品
const selectedCartItems = computed(() => {
  return cartItems.value.filter((item) => item.selected === 1 || item.selected === true);
});

// 计算小计
const subtotal = computed(() => {
  return selectedCartItems.value.reduce(
    (sum, item) => sum + item.price * item.quantity,
    0
  );
});

// 计算运费
const shipping = computed(() => {
  return subtotal.value > 100 ? 0 : 9.99;
});

// 计算税费
const tax = computed(() => {
  return Math.max(0, subtotal.value - discount.value) * 0.1;
});

// 计算总计
const total = computed(() => {
  return Math.max(0, subtotal.value - discount.value) + shipping.value + tax.value;
});

// 是否可以下单
const canPlaceOrder = computed(() => {
  return selectedCartItems.value.length > 0 && selectedAddressId.value > 0;
});

const applyCoupon = () => {
  const code = couponCode.value?.trim();
  if (!code) {
    ElMessage.warning("请输入优惠券码");
    return;
  }
  if (subtotal.value <= 0) {
    ElMessage.warning("请先选择商品");
    return;
  }
  request({
    url: "/coupon/preview",
    method: "post",
    data: { couponCode: code, orderAmount: subtotal.value },
  })
    .then((response: any) => {
      const body = response?.body;
      if (body) {
        discount.value = Number(body.discountAmount) || 0;
        selectedUserCouponId.value = body.userCouponId;
        couponName.value = body.couponName || code;
        couponApplied.value = true;
        ElMessage.success(`已优惠 $${discount.value.toFixed(2)}`);
      }
    })
    .catch(() => {
      couponApplied.value = false;
      discount.value = 0;
      selectedUserCouponId.value = null;
      ElMessage.error("优惠券不可用");
    });
};

// 下单
const placeOrder = () => {
  if (!selectedAddressId.value) {
    ElMessage.error("Please select a shipping address");
    return;
  }

  // 获取选中的购物车商品
  const selectedCart = cartItems.value.filter(
    (item) => item.selected === 1 || item.selected === true
  );

  if (selectedCart.length === 0) {
    ElMessage.error("Please select at least one product");
    return;
  }

  // 提取选中购物车商品的 ID
  const cartIds = selectedCart.map((item) => item.id);

  // 调用下单接口
  const payload: Record<string, unknown> = {
    addressId: selectedAddressId.value,
    cartIds: cartIds,
    remark: orderRemark.value || "",
  };
  if (selectedUserCouponId.value) {
    payload.userCouponId = selectedUserCouponId.value;
  }
  if (checkoutActivityId.value) {
    payload.activityId = checkoutActivityId.value;
  }
  if (checkoutGroupNo.value?.trim()) {
    payload.groupNo = checkoutGroupNo.value.trim();
  }

  request({
    url: "/cart/checkout",
    method: "post",
    data: payload,
  })
    .then((response: any) => {
      if (
        response &&
        (response.statusCode === "OK" || response.statusCodeValue === 200)
      ) {
        ElMessage.success("Order placed successfully!");
        orderRemark.value = "";
        sessionStorage.removeItem("checkout_userCouponId");
        clearCheckoutActivity();
        couponApplied.value = false;
        discount.value = 0;
        selectedUserCouponId.value = null;
        setTimeout(() => {
          // window.open(`/orders`, "_blank");
          window.open(`/orders?payment=${selectedPaymentMethod.value}`, "_blank");
          router.push("/shoppingCart");
        }, 1500);
      } else {
        ElMessage.error("Failed to place order");
        // 清空备注
        orderRemark.value = "";
      }
    })
    .catch((error: any) => {
      // 清空备注
      orderRemark.value = "";
      console.error("Place order failed:", error);
      ElMessage.error("Failed to place order");
    });
};

// 初始化
onMounted(() => {
  const saved = sessionStorage.getItem("checkout_userCouponId");
  if (saved) {
    selectedUserCouponId.value = Number(saved);
  }
  getAddressList();
  getCartList();
  loadCheckoutActivity();
});
</script>

<style lang="scss" scoped>
@use "@/styles/variables.scss" as *;
@use "@/pages/styles/Checkout.scss" as *;

.activity-summary {
  margin-bottom: 16px;
}
.activity-checkout-line {
  margin: 8px 0;
  font-size: 14px;
  color: #606266;
}
</style>
