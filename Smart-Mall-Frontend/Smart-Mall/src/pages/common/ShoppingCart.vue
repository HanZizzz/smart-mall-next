<template>
  <div class="shopping-cart-page">
    <!-- 顶部欢迎条 -->
    <TopBar />

    <!-- 导航栏组件 -->
    <NavBar />

    <!-- 页面标题 -->
    <section class="page-header">
      <div class="container">
        <h1 class="page-title">Shopping Cart</h1>
        <div class="breadcrumb"><a href="/">Home</a> / Shopping Cart</div>
      </div>
    </section>

    <!-- 购物车内容 -->
    <section class="cart-content">
      <div class="container">
        <el-row :gutter="40">
          <!-- 购物车商品列表 -->
          <el-col :span="16" :xs="24" :sm="24" :md="16">
            <div class="cart-items">
              <div class="cart-header">
                <h2>Cart Items ({{ cartItems.length }})</h2>
                <div class="cart-header-actions">
                  <!-- <el-checkbox v-model="isAllSelected" @change="toggleAllSelect">
                    Select All
                  </el-checkbox> -->
                </div>
                <el-button
                  v-if="cartItems.length > 0"
                  type="danger"
                  plain
                  size="small"
                  @click="clearCart"
                >
                  Clear Cart
                </el-button>
              </div>

              <!-- 空购物车状态 -->
              <div v-if="cartItems.length === 0" class="empty-cart">
                <el-icon :size="80" color="#ee9ca7"><ShoppingCart /></el-icon>
                <h3>Your cart is empty</h3>
                <p>Looks like you haven't added any items to your cart yet.</p>
                <el-button type="primary" size="large" @click="goToShop">
                  Continue Shopping
                </el-button>
              </div>

              <!-- 商品列表 -->
              <div v-else class="cart-list">
                <div v-for="item in cartItems" :key="item.id" class="cart-item">
                  <div class="item-select">
                    <el-checkbox
                      v-model="item.selected"
                      :true-value="1"
                      :false-value="0"
                      @change="toggleSelect(item, $event)"
                    >
                    </el-checkbox>
                  </div>
                  <div class="item-image">
                    <img :src="item.image" :alt="item.name" />
                  </div>
                  <div class="item-details">
                    <h3 class="item-name">{{ item.name }}</h3>
                    <p class="item-category">{{ item.category }}</p>
                    <div class="item-price">${{ item.price.toFixed(2) }}</div>
                  </div>
                  <div class="item-quantity">
                    <el-input-number
                      v-model="item.quantity"
                      :min="1"
                      :max="item.stock"
                      size="small"
                      @change="updateQuantity(item)"
                    />
                  </div>
                  <div class="item-total">
                    <div class="total-price">
                      ${{ (item.price * item.quantity).toFixed(2) }}
                    </div>
                  </div>
                  <div class="item-actions">
                    <el-button
                      type="danger"
                      :icon="Delete"
                      circle
                      size="small"
                      @click="removeItem(item.id)"
                    />
                  </div>
                </div>
              </div>
            </div>
          </el-col>

          <!-- 购物车总计 -->
          <el-col :span="8" :xs="24" :sm="24" :md="8">
            <div class="cart-summary">
              <h2>Order Summary</h2>

              <div class="summary-row">
                <span>Subtotal</span>
                <span>${{ subtotal.toFixed(2) }}</span>
              </div>

              <div class="summary-row">
                <span>Shipping</span>
                <span>{{ shipping === 0 ? "Free" : "$" + shipping.toFixed(2) }}</span>
              </div>

              <div class="summary-row">
                <span>Tax (10%)</span>
                <span>${{ tax.toFixed(2) }}</span>
              </div>

              <div class="summary-divider"></div>

              <div class="summary-row total">
                <span>Total</span>
                <span>${{ selectedTotalAmount.toFixed(2) }}</span>
              </div>

              <!-- 优惠券输入 -->
              <div class="coupon-section">
                <el-input
                  v-model="couponCode"
                  placeholder="Enter coupon code"
                  size="default"
                >
                  <template #append>
                    <el-button @click="applyCoupon">Apply</el-button>
                  </template>
                </el-input>
                <div v-if="couponApplied" class="coupon-success">
                  <el-icon><SuccessFilled /></el-icon>
                  Coupon applied! You saved ${{ discount.toFixed(2) }}
                </div>
              </div>

              <!-- 结账按钮 -->
              <el-button
                type="primary"
                size="large"
                class="checkout-btn"
                :disabled="cartItems.length === 0"
                @click="checkout"
              >
                Proceed to Checkout
              </el-button>

              <!-- 继续购物链接 -->
              <div class="continue-shopping">
                <a href="/shop">
                  <el-icon><ArrowLeft /></el-icon>
                  Continue Shopping
                </a>
              </div>

              <!-- 安全支付提示 -->
              <div class="secure-checkout">
                <el-icon><Lock /></el-icon>
                <span>Secure checkout powered by SSL encryption</span>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>
    </section>

    <!-- 推荐商品 -->
    <!-- 暂时不保留v-if="cartItems.length > 0" -->
    <section class="recommended-section">
      <div class="container">
        <h2 class="section-title">You May Also Like</h2>
        <el-row :gutter="24">
          <el-col
            v-for="product in recommendedProducts"
            :key="product.id"
            :span="6"
            :xs="12"
            :sm="8"
            :md="6"
          >
            <div class="product-card">
              <div class="product-image">
                <img :src="product.image" :alt="product.name" />
                <div class="product-actions">
                  <el-button
                    type="primary"
                    :icon="ShoppingCart"
                    circle
                    class="btn-gradient"
                    @click="addToCart(product)"
                  />
                </div>
              </div>
              <div class="product-info">
                <h4 class="product-name">{{ product.name }}</h4>
                <div class="product-price">${{ product.price.toFixed(2) }}</div>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>
    </section>

    <!-- 页脚 -->
    <Footer />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from "vue";
import { useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import TopBar from "@/components/TopBar.vue";
import NavBar from "@/components/NavBar.vue";
import Footer from "@/components/Footer.vue";
import {
  ShoppingCart,
  Delete,
  SuccessFilled,
  ArrowLeft,
  Lock,
} from "@element-plus/icons-vue";
import { getCartCount } from "@/api/user";
import { getPersonalizedRecommendations } from "@/api/product";
import request from "@/utils/request";

// 路由
const router = useRouter();

// 购物车商品数据类型
interface CartItem {
  id: number;
  userId: number;
  productId: number;
  productName: string;
  productImage: string;
  productSku: string;
  price: number;
  quantity: number;
  selected: number | boolean;
  subtotal: number;
  createTime: string;
  updateTime: string;
  name?: string;
  category?: string;
  stock?: number;
  image?: string;
}

// 推荐商品数据类型
interface RecommendedProduct {
  id: number;
  name: string;
  price: number;
  image: string;
}

// 购物车商品
const cartItems = ref<CartItem[]>([]);

// 推荐商品
const recommendedProducts = ref<RecommendedProduct[]>([]);

// 获取推荐商品
const getRecommendedProducts = () => {
  getPersonalizedRecommendations()
    .then((response: any) => {
      console.log("=== 获取推荐商品 ===");
      console.log("完整响应:", response);
      console.log("response.body:", response.body);
      console.log("response.body.recommendations:", response.body?.recommendations);

      // 从 body.recommendations 中获取推荐商品列表
      if (response && response.body && response.body.recommendations) {
        const products = response.body.recommendations.map((item: any) => ({
          id: item.productId,
          name: item.productName,
          price: item.price,
          image: item.mainImage
            ? import.meta.env.VITE_IMG_BASE_URL + item.mainImage
            : "https://images.unsplash.com/photo-1549298916-b41d501d3772?w=300&h=300&fit=crop",
        }));
        recommendedProducts.value = products;
        console.log("处理后的推荐商品:", products);
        console.log("推荐商品数量:", products.length);
      } else {
        console.log("推荐商品数据不存在");
      }
    })
    .catch((error: any) => {
      console.error("获取推荐商品失败:", error);
    });
};

// 优惠券
const couponCode = ref("");
const couponApplied = ref(false);
const discount = ref(0);
const selectedUserCouponId = ref<number | null>(null);

// 获取购物车列表
const getCartList = () => {
  request({
    url: "/cart/my-list",
    method: "get",
  })
    .then((response: any) => {
      console.log("购物车接口返回数据:", response);
      if (response && response.body) {
        cartItems.value = response.body.map((item: any) => {
          console.log("商品图片原始值:", item.productImage);
          const imageUrl = item.productImage
            ? import.meta.env.VITE_IMG_BASE_URL + item.productImage
            : item.productImage;
          console.log("拼接后的图片URL:", imageUrl);
          return {
            ...item,
            name: item.productName,
            image: imageUrl,
            category: item.productSku,
            selected: item.selected,
            stock: 10, // 默认库存
          };
        });
        console.log("处理后的购物车商品:", cartItems.value);
        // 获取购物车列表后重新获取选中商品的总计金额
        getSelectedTotalAmount();
      }
    })
    .catch((error: any) => {
      console.error("获取购物车列表失败:", error);
      ElMessage.error("获取购物车列表失败");
    });
};

// 初始化
onMounted(() => {
  getCartList();
  getRecommendedProducts();
});

// 计算小计
const subtotal = computed(() => {
  return cartItems.value.reduce((sum, item) => sum + item.subtotal, 0);
});

// 计算运费
const shipping = computed(() => {
  return subtotal.value > 100 ? 0 : 9.99;
});

// 计算税费
const tax = computed(() => {
  return (subtotal.value - discount.value) * 0.1;
});

// 计算总计（基于本地计算）
const total = computed(() => {
  return subtotal.value - discount.value + shipping.value + tax.value;
});

// 订单总计（从接口获取）
const selectedTotalAmount = ref(0);

// 获取选中商品的总计金额
const getSelectedTotalAmount = () => {
  console.log("=== 开始调用 getSelectedTotalAmount ===");
  request({
    url: "/cart/selected/total-amount",
    method: "get",
  })
    .then((response: any) => {
      console.log("获取选中商品总计金额成功:", response);
      console.log("response.body:", response.body);
      if (response && response.body !== undefined && response.body !== null) {
        selectedTotalAmount.value = response.body;
        console.log("选中商品总计金额(接口):", selectedTotalAmount.value);
        console.log("=== getSelectedTotalAmount 完成 ===");
      } else {
        console.warn("接口返回的数据无效:", response);
        selectedTotalAmount.value = 0;
      }
    })
    .catch((error: any) => {
      console.error("获取选中商品总计金额失败:", error);
      selectedTotalAmount.value = 0;
      ElMessage.error("获取购物车金额失败，请稍后重试");
    });
};

// 更新商品数量
const updateQuantity = (item: CartItem) => {
  // 记录原始的 selected 状态
  const originalSelected = item.selected;
  // 调用更新购物车接口
  request({
    url: "/cart/update/comprehensive",
    method: "put",
    data: {
      cartId: item.id,
      quantity: item.quantity,
      selected: item.selected,
    },
  })
    .then((response: any) => {
      console.log("更新购物车商品数量成功:", response);
      ElMessage.success("商品数量更新成功");
      window.dispatchEvent(new CustomEvent("cart-changed"));
      // 更新成功后，从接口返回的数据中获取最新的 selected 状态
      if (response && response.body) {
        item.selected = response.body.selected;
      }
      // 数量改变后重新获取选中商品的总计金额
      getSelectedTotalAmount();
    })
    .catch((error: any) => {
      console.error("更新购物车商品数量失败:", error);
      ElMessage.error("更新购物车商品数量失败");
      // 恢复数量
      request({
        url: "/cart/my-list",
        method: "get",
      }).then((response: any) => {
        if (response && response.body) {
          cartItems.value = response.body.map((item: any) => ({
            ...item,
            name: item.productName,
            image: item.productImage
              ? import.meta.env.VITE_IMG_BASE_URL + "/" + item.productImage
              : item.productImage,
            category: item.productSku,
            stock: 10,
          }));
        }
        // 恢复后重新获取选中商品的总计金额
        getSelectedTotalAmount();
      });
    });
};

// 选择/取消选择商品
const toggleSelect = (item: CartItem, selected: any) => {
  console.log(
    "toggleSelect 被调用，商品 ID:",
    item.id,
    "当前 selected:",
    item.selected,
    "事件参数 selected:",
    selected
  );
  // 记录原始的 selected 状态
  const originalSelected = item.selected;
  // 将 selected 转换为数字类型
  const newSelected = selected === 1 || selected === true ? 1 : 0;
  console.log("新的 selected 值:", newSelected);
  item.selected = newSelected;
  // 调用更新购物车接口
  request({
    url: "/cart/update/comprehensive",
    method: "put",
    data: {
      cartId: item.id,
      quantity: item.quantity,
      selected: newSelected,
    },
  })
    .then((response: any) => {
      console.log("选择/取消选择商品成功:", response);
      // 更新成功后，从接口返回的数据中获取最新的 selected 状态
      if (response && response.body) {
        item.selected = response.body.selected;
        console.log("从接口更新后的 selected:", item.selected);
      }
      // 选中状态改变后重新获取选中商品的总计金额
      getSelectedTotalAmount();
    })
    .catch((error: any) => {
      console.error("选择/取消选择商品失败:", error);
      // 恢复选择状态为原始状态
      item.selected = originalSelected;
      console.log("恢复后的 selected:", item.selected);
      // 恢复后重新获取选中商品的总计金额
      getSelectedTotalAmount();
    });
};

// 删除商品
const removeItem = (id: number) => {
  // 调用删除购物车接口
  request({
    url: "/cart/remove",
    method: "delete",
    data: { cartIds: [id] },
  })
    .then((response: any) => {
      console.log("删除购物车商品成功:", response);
      // 删除成功后重新获取购物车列表
      getCartList();
      window.dispatchEvent(new CustomEvent("cart-changed"));
      // 删除商品后重新获取选中商品的总计金额
      getSelectedTotalAmount();
      ElMessage.success("商品已从购物车移除");
    })
    .catch((error: any) => {
      console.error("删除购物车商品失败:", error);
      ElMessage.error("删除购物车商品失败");
    });
};

// 清空购物车
const clearCart = () => {
  // 调用清空购物车接口
  request({
    url: "/cart/clear",
    method: "delete",
  })
    .then((response: any) => {
      console.log("清空购物车成功:", response);
      // 清空成功后重新获取购物车列表
      getCartList();
      window.dispatchEvent(new CustomEvent("cart-changed"));
      // 清空购物车后重新获取选中商品的总计金额
      getSelectedTotalAmount();
      ElMessage.success("购物车已清空");
    })
    .catch((error: any) => {
      console.error("清空购物车失败:", error);
      ElMessage.error("清空购物车失败");
    });
};

// 应用优惠券（调用后端试算）
const applyCoupon = () => {
  const code = couponCode.value?.trim();
  if (!code) {
    ElMessage.warning("请输入优惠券码");
    return;
  }
  const amount = subtotal.value > 0 ? subtotal.value : selectedTotalAmount.value;
  if (amount <= 0) {
    ElMessage.warning("请先选择商品");
    return;
  }
  request({
    url: "/coupon/preview",
    method: "post",
    data: { couponCode: code, orderAmount: amount },
  })
    .then((response: any) => {
      const body = response?.body;
      if (body) {
        discount.value = Number(body.discountAmount) || 0;
        selectedUserCouponId.value = body.userCouponId;
        couponApplied.value = true;
        ElMessage.success(`已使用「${body.couponName}」，优惠 $${discount.value.toFixed(2)}`);
      }
    })
    .catch((error: any) => {
      console.error("优惠券试算失败", error);
      couponApplied.value = false;
      discount.value = 0;
      selectedUserCouponId.value = null;
      ElMessage.error(error?.message || "优惠券不可用");
    });
};

// 结账
const checkout = () => {
  if (selectedUserCouponId.value) {
    sessionStorage.setItem(
      "checkout_userCouponId",
      String(selectedUserCouponId.value)
    );
  } else {
    sessionStorage.removeItem("checkout_userCouponId");
  }
  router.push("/checkout");
};

// 去购物
const goToShop = () => {
  router.push("/shop");
};

// 添加到购物车
const addToCart = (product: any) => {
  console.log("添加商品到购物车:", product);
  request({
    url: "/cart/add",
    method: "post",
    data: {
      productId: product.id,
      productSku: "pro",
      quantity: 1,
      selected: 1,
    },
  })
    .then((response: any) => {
      console.log("添加商品到购物车成功:", response);
      if (
        response &&
        (response.statusCode === "OK" || response.statusCodeValue === 200)
      ) {
        ElMessage.success("商品已添加到购物车");
        window.dispatchEvent(new CustomEvent("cart-changed"));
        // 添加成功后重新获取购物车列表和推荐商品
        getCartList();
        getRecommendedProducts();
      } else {
        ElMessage.error("添加商品到购物车失败");
      }
    })
    .catch((error: any) => {
      console.error("添加商品到购物车失败:", error);
      ElMessage.error("添加商品到购物车失败");
    });
};

// 全选/取消全选
const toggleAllSelect = () => {
  const newSelectedStatus = !isAllSelected.value;
  console.log("toggleAllSelect 被调用，新状态:", newSelectedStatus);
  isAllSelected.value = newSelectedStatus;
  // 先更新本地选中状态
  const selectedValue = newSelectedStatus ? 1 : 0;
  cartItems.value.forEach((item) => {
    item.selected = selectedValue;
  });
  // 调用更新购物车接口，批量更新所有商品的 selected 状态
  const updatePromises = cartItems.value.map((item) => {
    return request({
      url: "/cart/update/comprehensive",
      method: "put",
      data: {
        cartId: item.id,
        quantity: item.quantity,
        selected: selectedValue,
      },
    })
      .then((response: any) => {
        console.log("全选/取消全选商品成功:", response, "商品 ID:", item.id);
        // 更新成功后，从接口返回的数据中获取最新的 selected 状态
        if (response && response.body) {
          item.selected = response.body.selected;
        }
      })
      .catch((error: any) => {
        console.error("全选/取消全选商品失败:", error, "商品 ID:", item.id);
      });
  });
  // 等待所有请求完成
  Promise.all(updatePromises)
    .then(() => {
      console.log("所有商品的选中状态已更新");
      // 全选/取消全选后重新获取选中商品的总计金额
      getSelectedTotalAmount();
    })
    .catch((error: any) => {
      console.error("更新所有商品选中状态失败:", error);
    });
};

// 是否全选
const isAllSelected = ref(false);

// 监听购物车商品变化，检查是否全选
watch(
  cartItems,
  () => {
    if (cartItems.value.length > 0) {
      isAllSelected.value = cartItems.value.every(
        (item) => item.selected === 1 || item.selected === true
      );
    } else {
      isAllSelected.value = false;
    }
  },
  { deep: true }
);
</script>

<style lang="scss" scoped>
@use "@/styles/variables.scss" as *;
@use "@/pages/styles/ShoppingCart.scss" as *;
</style>
