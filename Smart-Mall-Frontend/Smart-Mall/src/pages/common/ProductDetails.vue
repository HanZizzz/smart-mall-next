<template>
  <div class="product-details-page">
    <!-- 顶部欢迎条 -->
    <TopBar />

    <!-- 导航栏组件 -->
    <NavBar />

    <!-- 面包屑导航 -->
    <!-- <section class="breadcrumb-section">
      <div class="container">
        <el-breadcrumb separator="/">
          <el-breadcrumb-item><a href="/shop">Shop</a></el-breadcrumb-item>
          <el-breadcrumb-item>Shop</el-breadcrumb-item>
          <el-breadcrumb-item>{{ product?.category }}</el-breadcrumb-item>
          <el-breadcrumb-item>{{ product?.name }}</el-breadcrumb-item>
        </el-breadcrumb>
      </div>
    </section> -->

    <!-- 商品详情区域 -->
    <section class="product-detail-section" v-if="product">
      <div class="container">
        <el-row :gutter="60">
          <!-- 商品图片轮播 -->
          <el-col :span="12" :xs="24" :md="12">
            <div class="product-gallery">
              <div class="main-image" v-if="showVideo && product.videoUrl">
                <video
                  class="main-product-video"
                  :src="resolveMediaUrl(product.videoUrl)"
                  controls
                  playsinline
                  muted
                  autoplay
                />
              </div>
              <div class="main-image" v-else>
                <el-image
                  :src="currentImage || '/placeholder.jpg'"
                  fit="cover"
                  class="main-product-image"
                  :preview-src-list="product.images.filter((img: string) => img)"
                  :initial-index="currentImageIndex"
                  @error="handleImageError"
                />
              </div>
              <div
                class="thumbnail-list"
                v-if="(product.images && product.images.length > 1) || product.videoUrl"
              >
                <div
                  v-if="product.videoUrl"
                  class="thumbnail"
                  :class="{ active: showVideo }"
                  @click="showVideo = true"
                >
                  <span class="video-thumb">▶ Video</span>
                </div>
                <div
                  v-for="(image, index) in product.images"
                  :key="index"
                  class="thumbnail"
                  :class="{ active: !showVideo && index === currentImageIndex }"
                  @click="showVideo = false; setCurrentImage(Number(index))"
                >
                  <el-image
                    :src="image || '/placeholder.jpg'"
                    fit="cover"
                    class="thumbnail-image"
                    @error="handleImageError"
                  />
                </div>
              </div>
            </div>
          </el-col>

          <!-- 商品信息 -->
          <el-col :span="12" :xs="24" :md="12">
            <div class="product-info">
              <!-- 商品标签 -->
              <div class="product-tags">
                <el-tag
                  v-if="product.tag"
                  :type="product.tag === 'Sale' ? 'danger' : 'success'"
                  effect="dark"
                  class="info-tag"
                >
                  {{ product.tag }}
                </el-tag>
                <el-tag type="info" effect="plain" class="info-tag">
                  {{ product.category }}
                </el-tag>
              </div>

              <!-- 商品名称 -->
              <h1 class="product-name">{{ product.name }}</h1>

              <!-- 商品编码 -->
              <div class="product-spu">
                <span class="label">SPU:</span>
                <span class="value">{{ product.spu }}</span>
              </div>

              <!-- 商品评分和销量 -->
              <div class="product-meta">
                <div class="rating-section">
                  <el-rate
                    :model-value="product.rating || 0"
                    disabled
                    show-score
                    text-color="#ff9900"
                    score-template="{value}"
                  />
                </div>
                <div class="sales-section">
                  <el-icon><ShoppingCart /></el-icon>
                  <span>{{ product.sales }} sold</span>
                </div>
              </div>

              <!-- 营销活动 -->
              <div class="product-activities" v-if="productActivities.length > 0">
                <h3 class="section-title">优惠活动</h3>
                <div
                  v-for="act in productActivities"
                  :key="act.id"
                  class="activity-card"
                  :class="{ selected: selectedActivityId === act.id }"
                >
                  <el-tag
                    :type="act.activityType === 1 ? 'danger' : act.activityType === 3 ? 'warning' : 'success'"
                    size="small"
                  >
                    {{ activityTypeLabel(act.activityType) }}
                  </el-tag>
                  <span class="activity-name">{{ act.name }}</span>
                  <span v-if="act.activityType === 1 && act.activityPrice != null" class="activity-price">
                    秒杀价 ¥{{ Number(act.activityPrice).toFixed(2) }}
                  </span>
                  <span v-else-if="act.activityType === 2" class="activity-desc">
                    满 ¥{{ act.minAmount }} 减 ¥{{ act.discountAmount }}
                  </span>
                  <span v-else-if="act.activityType === 3" class="activity-desc">
                    {{ act.groupSize }} 人成团
                  </span>
                  <el-button
                    v-if="act.activityType === 1"
                    type="danger"
                    size="small"
                    plain
                    @click="goCheckoutWithActivity(act.id)"
                  >
                    秒杀下单
                  </el-button>
                  <template v-else-if="act.activityType === 3">
                    <el-input
                      v-model="groupNoInput"
                      placeholder="团号（加入已有团）"
                      size="small"
                      class="group-no-input"
                      clearable
                    />
                    <el-button type="warning" size="small" @click="goCheckoutWithActivity(act.id, groupNoInput)">
                      参与拼团
                    </el-button>
                    <el-button type="warning" size="small" plain @click="goCheckoutWithActivity(act.id)">
                      开团
                    </el-button>
                  </template>
                </div>
                <p class="activity-hint">满减活动将在结算时由系统自动计算</p>
              </div>

              <!-- 商品价格 -->
              <div class="product-price-section">
                <div class="current-price">
                  <span class="price-label">Price:</span>
                  <span class="price-value"
                    >${{ displayPrice.toFixed(2) }}</span
                  >
                  <el-tag v-if="flashActivity" type="danger" size="small" class="flash-tag">秒杀</el-tag>
                </div>
                <div class="original-price" v-if="product.oldPrice">
                  <span class="original-label">Original:</span>
                  <span class="original-value"
                    >${{ product.oldPrice.toFixed(2) }}</span
                  >
                  <el-tag type="danger" size="small" class="discount-tag">
                    {{
                      Math.round((1 - product.price / product.oldPrice) * 100)
                    }}% OFF
                  </el-tag>
                </div>
              </div>

              <!-- 商品描述 -->
              <div class="product-description">
                <h3 class="section-title">Description</h3>
                <p class="description-text">{{ product.description }}</p>
              </div>

              <!-- SKU 规格（有 product_sku 数据时必选） -->
              <div class="product-sku-section" v-if="skuList.length > 0">
                <h3 class="section-title">规格</h3>
                <el-radio-group v-model="selectedSkuCode" class="sku-radio-group">
                  <el-radio
                    v-for="sku in skuList"
                    :key="sku.skuCode"
                    :value="sku.skuCode"
                    :disabled="sku.stock <= 0"
                  >
                    {{ formatSkuLabel(sku) }} — ¥{{ sku.price }}（库存 {{ sku.stock }}）
                  </el-radio>
                </el-radio-group>
              </div>

              <!-- 商品规格 -->
              <div class="product-specs">
                <h3 class="section-title">Specifications</h3>
                <div class="specs-grid">
                  <div class="spec-item">
                    <span class="spec-label">Brand:</span>
                    <span class="spec-value">{{ product.brand }}</span>
                  </div>
                  <div class="spec-item">
                    <span class="spec-label">Stock:</span>
                    <span class="spec-value">{{ product.stock }}</span>
                  </div>
                  <div class="spec-item">
                    <span class="spec-label">SalesVolume:</span>
                    <span class="spec-value">{{ product.salesVolume }}</span>
                  </div>
                  <!-- <div class="spec-item">
                    <span class="spec-label">Origin:</span>
                    <span class="spec-value">{{ product.origin }}</span>
                  </div> -->
                </div>
              </div>

              <!-- 购买按钮 -->
              <div class="purchase-actions">
                <el-button
                  type="primary"
                  size="large"
                  class="btn-add-cart"
                  @click="addToCart"
                >
                  <el-icon><ShoppingCart /></el-icon>
                  Add to Cart
                </el-button>
                <!-- <el-button size="large" class="btn-buy-now">
                  Buy Now
                </el-button> -->
                <el-button circle class="btn-wishlist">
                  <el-icon><Star /></el-icon>
                </el-button>
              </div>

              <!-- 客服信息 -->
              <div class="customer-service">
                <el-icon><Service /></el-icon>
                <div class="service-info">
                  <h4>Need Help?</h4>
                  <p>Contact our customer service for assistance</p>
                  <p>You can send mail: support@example.com</p>
                  <el-link type="primary" :underline="false" @click="toContact()">
                    <el-icon><ChatDotRound /></el-icon>
                    Start Chat
                  </el-link>
                </div>
              </div>
            </div>
          </el-col>
        </el-row>

        <!-- 商品评论区 -->
        <section class="reviews-section" v-if="product && product.reviews">
          <div class="section-header">
            <h2 class="section-title">Customer Reviews</h2>
            
            <el-input label-width="100px" v-model="comment.CustomerReviews" placeholder="Customer Reviews"/>
            
            <el-button type="primary" class="btn-write-review" @click="submitComment">
              Write a Review
            </el-button>
          </div>

          <div
            class="reviews-summary"
            v-if="product.reviews && product.reviews.length > 0"
          >
            <div class="overall-rating">
              <div class="rating-number">{{ product.rating.toFixed(1) }}</div>
              <el-rate
                :model-value="product.rating"
                disabled
                show-score
                text-color="#ff9900"
              />
              <div class="total-reviews">
                Based on {{ product.reviews.length }} reviews
              </div>
            </div>

            <div class="rating-bars">
              <!-- <div class="rating-bar" v-for="star in 5" :key="star">
                <span class="star-label">{{ 6 - star }} stars</span>
                <div class="bar-container">
                  <div
                    class="bar-fill"
                    :style="{ width: getRatingPercentage(6 - star) + '%' }"
                  ></div>
                </div>
                <span class="rating-count">{{ getRatingCount(6 - star) }}</span>
              </div> -->
            </div>
          </div>

          <div
            class="reviews-list"
            v-if="product.reviews && product.reviews.length > 0"
          >
            <div
              class="review-item"
              v-for="review in product.reviews"
              :key="review.id"
            >
              <div class="review-header">
                <div class="reviewer-info">
                  <el-avatar :size="40" :src="review.avatar" />
                  <div class="reviewer-details">
                    <h4 class="reviewer-name">{{ review.name }}</h4>
                    <span class="review-date">{{ review.date }}</span>
                  </div>
                </div>
                <el-rate
                  :model-value="review.rating || 0"
                  disabled
                  show-score
                  text-color="#ff9900"
                />
              </div>
              <p class="review-content">{{ review.content }}</p>
              <div
                class="review-images"
                v-if="review.images && review.images.length > 0"
              >
                <el-image
                  v-for="(img, idx) in review.images"
                  :key="idx"
                  :src="img || '/placeholder.jpg'"
                  fit="cover"
                  class="review-image"
                  :preview-src-list="review.images"
                  @error="handleImageError"
                />
              </div>
              <!-- <div class="review-actions">
                <el-button text>
                  <el-icon><Star /></el-icon>
                  Helpful ({{ review.helpful }})
                </el-button>
                <el-button text>
                  <el-icon><ChatDotRound /></el-icon>
                  Reply
                </el-button>
              </div> -->
            </div>
          </div>
        </section>
      </div>
    </section>

    <!-- 底部区域 -->
    <Footer />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import {
  Star,
  ShoppingCart,
  Service,
  ChatDotRound,
} from "@element-plus/icons-vue";
import NavBar from "@/components/NavBar.vue";
import Footer from "@/components/Footer.vue";
import TopBar from "@/components/TopBar.vue";
import request from "@/utils/request";
import { listProductSkus, type ProductSkuVo } from "@/api/productSku";
import {
  listProductActivities,
  activityTypeLabel,
  ActivityType,
  type ActivityVo,
} from "@/api/activity";
import { ElMessage } from "element-plus";

const route = useRoute();
const router = useRouter();
const productId = computed(() => route.params.id as string);

const currentImageIndex = ref<number>(0);
const showVideo = ref(false);
const currentImage = computed(
  () => product.value?.images[currentImageIndex.value] || ""
);

const product = ref<any>(null);
const skuList = ref<ProductSkuVo[]>([]);
const selectedSkuCode = ref("");
const productActivities = ref<ActivityVo[]>([]);
const selectedActivityId = ref<number | null>(null);
const groupNoInput = ref("");

const flashActivity = computed(() =>
  productActivities.value.find((a) => a.activityType === ActivityType.FLASH)
);

const displayPrice = computed(() => {
  if (!product.value) return 0;
  const sku = skuList.value.find((s) => s.skuCode === selectedSkuCode.value);
  const base = sku ? Number(sku.price) : Number(product.value.price);
  const flash = flashActivity.value;
  if (flash?.activityPrice != null) {
    if (!flash.skuCode || flash.skuCode === selectedSkuCode.value || !selectedSkuCode.value) {
      return Number(flash.activityPrice);
    }
  }
  return base;
});

const loadProductActivities = async (id: number) => {
  try {
    const res = (await listProductActivities(id)) as { body?: ActivityVo[] };
    productActivities.value = Array.isArray(res.body) ? res.body : [];
  } catch {
    productActivities.value = [];
  }
};

const goCheckoutWithActivity = async (activityId: number, groupNo?: string) => {
  if (!product.value) return;
  if (skuList.value.length > 0 && !selectedSkuCode.value) {
    ElMessage.warning("请先选择商品规格");
    return;
  }
  try {
    const response = (await request({
      url: "/cart/add",
      method: "post",
      data: {
        productId: product.value.id,
        productSku: selectedSkuCode.value || undefined,
        quantity: 1,
        selected: 1,
        comment: { commentTemp: "" },
      },
    })) as { statusCode?: string };
    if (response?.statusCode !== "OK") {
      ElMessage.error("加入购物车失败");
      return;
    }
    window.dispatchEvent(new CustomEvent("cart-changed"));
    sessionStorage.setItem("checkout_activityId", String(activityId));
    if (groupNo?.trim()) {
      sessionStorage.setItem("checkout_groupNo", groupNo.trim());
    } else {
      sessionStorage.removeItem("checkout_groupNo");
    }
    selectedActivityId.value = activityId;
    router.push("/checkout");
  } catch {
    ElMessage.error("无法前往结算，请稍后重试");
  }
};

const formatSkuLabel = (sku: ProductSkuVo) => {
  try {
    const spec = JSON.parse(sku.specJson);
    return Object.entries(spec)
      .map(([k, v]) => `${k}:${v}`)
      .join(" / ");
  } catch {
    return sku.skuCode;
  }
};

const loadSkuList = async (id: number) => {
  try {
    const response = await listProductSkus(id);
    const res = response as any;
    if (res.statusCode === "OK" && Array.isArray(res.body)) {
      skuList.value = res.body;
      const first =
        skuList.value.find((s) => s.stock > 0) ?? skuList.value[0];
      if (first) selectedSkuCode.value = first.skuCode;
    }
  } catch (e) {
    console.warn("SKU 列表加载失败或未配置", e);
  }
};

// 临时评论内容数据
const comment = ref({
  productCommentId: null,
  CustomerReviews:""
})
// 临时评论提交
const submitComment = async ()=>{
  // 临时评论内容数据对象
  const tempComment = {
    productId:comment.value.productCommentId,
    content:comment.value.CustomerReviews
  };
  try {
    const response = await request.post(`/user/comment`, tempComment);

    const res = response as any;

    if (res.statusCode === "OK") {
      ElMessage.success({
        message: res.body,
        duration: 2000,
      });
      comment.value.CustomerReviews = "";
      window.location.reload();
    }
  } catch (error: any) {
      ElMessage.error({
        message: error.response.data.body.message,
        duration: 2000,
      });
    console.log("Failed to submit comment:", error.response.data.body);
  }
  
  // console.log("--++--"+comment.value.CustomerReviews)
  // console.log("--++--"+comment.value.productCommentId)
}

const imgBaseUrl = import.meta.env.VITE_IMG_BASE_URL;

const resolveMediaUrl = (url: string) => {
  if (!url) return "";
  if (url.startsWith("http")) return url;
  return `${imgBaseUrl}${url}`;
};

// 加载商品详情
const loadProduct = async (id: string) => {
  try {
    const response = await request.get(`/product-det/detail?productId=${id}`);

    console.log("商品详情响应:", response);
    const res = response as any;

    if (res.statusCode === "OK" && res.body) {
      const body = res.body;

      // 拼接图片URL
      const mainImage = body.mainImage ? `${imgBaseUrl}${body.mainImage}` : "";
      const images = (body.images || [])
        .map((img: string) => (img ? `${imgBaseUrl}${img}` : ""))
        .filter((img: string) => img); // 过滤掉空图片

      // 确保至少有一个图片
      const finalImages =
        images.length > 0 ? images : mainImage ? [mainImage] : [];

      product.value = {
        id: body.id,
        name: body.name,
        spu: body.spuCode,
        category: body.categoryName || "",
        tag: body.status === "1" ? "In Stock" : "Out of Stock",
        price: body.price || 0,
        oldPrice: body.originalPrice || body.price || 0,
        description: body.description || "",
        rating: body.browseScore ?? 4.5, // 默认评分
        sales: body.salesVolume || 0,
        images: finalImages,
        videoUrl: body.videoUrl || "",
        brand: body.brand,
        stock: body.stock,
        salesVolume: body.salesVolume,
        material: "N/A",
        dimensions: "N/A",
        weight: "N/A",
        origin: body.brand || "Unknown",
        reviews: [], // 评论数据需要额外获取
      };
      // 临时评论对象获取商品id
      comment.value.productCommentId = product.value.id;
      await loadSkuList(body.id);
      await loadProductActivities(body.id);
      loadProductComment(productId.value);
      // console.log("商品评论：",product.value.reviews);
    }
  } catch (error) {
    console.error("Failed to load product:", error);
  }
};

// 添加到购物车
const addToCart = () => {
  if (!product.value) {
    ElMessage.warning("商品信息加载中，请稍后再试");
    return;
  }

  if (skuList.value.length > 0 && !selectedSkuCode.value) {
    ElMessage.warning("请选择商品规格");
    return;
  }

  request({
    url: "/cart/add",
    method: "post",
    data: {
      productId: product.value.id,
      productSku: selectedSkuCode.value || undefined,
      quantity: 1,
      selected: 1,
      comment: {
        commentTemp: "",
      },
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
      } else {
        ElMessage.error("添加商品到购物车失败");
      }
    })
    .catch((error: any) => {
      console.error("添加商品到购物车失败:", error);
      ElMessage.error("添加商品到购物车失败");
    });
};

const setCurrentImage = (index: number) => {
  currentImageIndex.value = index;
};

const toContact = () => {
  if (product.value?.id) {
    router.push({ path: "/chat", query: { productId: String(product.value.id) } });
  } else {
    router.push("/chat");
  }
};

const handleImageError = (e: Event) => {
  const target = e.target as HTMLImageElement;
  if (target) {
    target.src = "/placeholder.jpg";
  }
};

const getRatingPercentage = (stars: number) => {
  if (!product.value) return 0;
  const count = product.value.reviews.filter(
    (r: any) => r.rating === stars
  ).length;
  return (count / product.value.reviews.length) * 100;
};

const getRatingCount = (stars: number) => {
  if (!product.value) return 0;
  return product.value.reviews.filter((r: any) => r.rating === stars).length;
};

onMounted(() => {
  if (productId.value) {
    loadProduct(productId.value);
  }
});

// 加载商品评论详情
const loadProductComment = async (id: String) => {
  const page = {
    currentPage: 1,
    pageSize: 10,
    productId: id,
  };
  try {
    const response = await request.get(`/user/comment/list`, {
      params: page,
    });

    // console.log("商品评论详情响应:", response);
    const res = response as any;

    if (res.statusCode === "OK") {
      console.log("商品评论详情响应res:", res.body);
      product.value.reviews = res.body;
      console.log("商品评论详情响应value:", product.value.reviews);
      
    }
  } catch (error) {
    console.error("Failed to load product:", error);
  }
};
</script>

<style scoped lang="scss">
@use "../styles/ProductDetails.scss";

.product-activities {
  margin: 20px 0;
  padding: 16px;
  background: #fafafa;
  border-radius: 8px;
  border: 1px solid #eee;
}
.activity-card {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
  padding: 10px 0;
  border-bottom: 1px dashed #e4e7ed;
  &:last-of-type {
    border-bottom: none;
  }
  &.selected {
    background: #fff7e6;
    padding: 10px;
    border-radius: 6px;
  }
}
.activity-name {
  font-weight: 500;
}
.activity-price {
  color: #f56c6c;
  font-weight: 600;
}
.activity-desc {
  color: #909399;
  font-size: 13px;
}
.group-no-input {
  width: 140px;
}
.activity-hint {
  margin-top: 8px;
  font-size: 12px;
  color: #909399;
}
.main-product-video {
  width: 100%;
  max-height: 520px;
  border-radius: 8px;
  background: #000;
}
.video-thumb {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
  font-size: 12px;
  color: #409eff;
}
.flash-tag {
  margin-left: 8px;
  vertical-align: middle;
}
</style>
