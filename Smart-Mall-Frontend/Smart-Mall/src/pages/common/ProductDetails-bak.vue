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
              <div class="main-image">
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
                v-if="product.images && product.images.length > 1"
              >
                <div
                  v-for="(image, index) in product.images"
                  :key="index"
                  class="thumbnail"
                  :class="{ active: index === currentImageIndex }"
                  @click="setCurrentImage(Number(index))"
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

              <!-- 商品价格 -->
              <div class="product-price-section">
                <div class="current-price">
                  <span class="price-label">Price:</span>
                  <span class="price-value">${{ product.price.toFixed(2) }}</span>
                </div>
                <div class="original-price" v-if="product.oldPrice">
                  <span class="original-label">Original:</span>
                  <span class="original-value">${{ product.oldPrice.toFixed(2) }}</span>
                  <el-tag type="danger" size="small" class="discount-tag">
                    {{ Math.round((1 - product.price / product.oldPrice) * 100) }}% OFF
                  </el-tag>
                </div>
              </div>

              <!-- 商品描述 -->
              <div class="product-description">
                <h3 class="section-title">Description</h3>
                <p class="description-text">{{ product.description }}</p>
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
                <el-button type="primary" size="large" class="btn-add-cart" @click="addToCart">
                  <el-icon><ShoppingCart /></el-icon>
                  Add to Cart
                </el-button>
                <el-button size="large" class="btn-buy-now"> Buy Now </el-button>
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
                  <el-link type="primary" :underline="false">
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
            <el-button type="primary" class="btn-write-review">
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
              <div class="rating-bar" v-for="star in 5" :key="star">
                <span class="star-label">{{ 6 - star }} stars</span>
                <div class="bar-container">
                  <div
                    class="bar-fill"
                    :style="{ width: getRatingPercentage(6 - star) + '%' }"
                  ></div>
                </div>
                <span class="rating-count">{{ getRatingCount(6 - star) }}</span>
              </div>
            </div>
          </div>

          <div class="reviews-list" v-if="product.reviews && product.reviews.length > 0">
            <div class="review-item" v-for="review in product.reviews" :key="review.id">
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
              <div class="review-images" v-if="review.images && review.images.length > 0">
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
              <div class="review-actions">
                <el-button text>
                  <el-icon><Star /></el-icon>
                  Helpful ({{ review.helpful }})
                </el-button>
                <el-button text>
                  <el-icon><ChatDotRound /></el-icon>
                  Reply
                </el-button>
              </div>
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
import { useRoute } from "vue-router";
import { Star, ShoppingCart, Service, ChatDotRound } from "@element-plus/icons-vue";
import NavBar from "@/components/NavBar.vue";
import Footer from "@/components/Footer.vue";
import TopBar from "@/components/TopBar.vue";
import request from "@/utils/request";
import { ElMessage } from "element-plus";

const route = useRoute();
const productId = computed(() => route.params.id as string);

const currentImageIndex = ref<number>(0);
const currentImage = computed(() => product.value?.images[currentImageIndex.value] || "");

// 模拟商品数据
const product = ref<any>(null);

// 获取图片基础URL
const imgBaseUrl = import.meta.env.VITE_IMG_BASE_URL;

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
      const finalImages = images.length > 0 ? images : mainImage ? [mainImage] : [];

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
        brand: body.brand,
        stock: body.stock,
        salesVolume: body.salesVolume,
        material: "N/A",
        dimensions: "N/A",
        weight: "N/A",
        origin: body.brand || "Unknown",
        reviews: [], // 评论数据需要额外获取
      };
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

  request({
    url: "/cart/add",
    method: "post",
    data: {
      productId: product.value.id,
      productSku: "pro",
      quantity: 1,
      selected: 1,
    },
  })
    .then((response: any) => {
      console.log("添加商品到购物车成功:", response);
      if (response && (response.statusCode === "OK" || response.statusCodeValue === 200)) {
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

const handleImageError = (e: Event) => {
  const target = e.target as HTMLImageElement;
  if (target) {
    target.src = "/placeholder.jpg";
  }
};

const getRatingPercentage = (stars: number) => {
  if (!product.value) return 0;
  const count = product.value.reviews.filter((r: any) => r.rating === stars).length;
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
</script>

<style scoped lang="scss">
@use '../styles/ProductDetails.scss';
</style>
