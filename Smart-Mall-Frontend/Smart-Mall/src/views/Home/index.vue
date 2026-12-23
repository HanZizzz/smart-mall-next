<template>
  <div class="home-page">
    <!-- 顶部欢迎条 -->
    <TopBar />

    <!-- 导航栏组件 -->
    <NavBar />

    <!-- 主横幅区域 -->
    <section class="hero-section">
      <div class="hero-slider">
        <div
          v-for="(slide, index) in slides"
          :key="slide.id"
          class="slide"
          :class="{ active: index === activeSlide }"
        >
          <div class="slide-content">
            <el-tag effect="plain" class="subtitle-tag">{{ slide.subtitle }}</el-tag>
            <h1 class="title">
              {{ slide.title }}<br /><span class="gradient-text">{{
                slide.subtitleText
              }}</span>
            </h1>
            <p class="description" v-html="slide.description"></p>
            <div class="cta-group">
              <el-button
                type="primary"
                size="large"
                class="btn-gradient"
                @click="handleActionsClick(`Collections`)"
                >Shop Collection</el-button
              >
              <el-button
                size="large"
                plain
                class="btn-outline-custom"
                @click="handleActionsClick(`Lookbook`)"
                >View Lookbook</el-button
              >
            </div>
          </div>
          <div class="slide-image">
            <el-image
              :src="slide.image"
              :preview-src-list="[slide.image]"
              fit="cover"
              class="hero-image"
            />
          </div>
        </div>
      </div>
      <div class="slider-dots">
        <span
          v-for="(slide, index) in slides"
          :key="slide.id"
          class="dot"
          :class="{ active: index === activeSlide }"
          @click="goToSlide(index)"
        ></span>
      </div>
    </section>

    <!-- 特色服务 -->
    <section class="features">
      <div class="container">
        <el-row :gutter="30">
          <el-col :span="6" :xs="24" :sm="12" :md="6">
            <div class="feature-item">
              <div class="feature-icon">
                <el-icon :size="32" color="#ee9ca7"><Clock /></el-icon>
              </div>
              <div class="feature-text">
                <h4>Fast Delivery</h4>
                <p>Free shipping on orders over $100</p>
              </div>
            </div>
          </el-col>
          <el-col :span="6" :xs="24" :sm="12" :md="6">
            <div class="feature-item">
              <div class="feature-icon">
                <el-icon :size="32" color="#ee9ca7"><Lock /></el-icon>
              </div>
              <div class="feature-text">
                <h4>Secure Payment</h4>
                <p>100% secure payment methods</p>
              </div>
            </div>
          </el-col>
          <el-col :span="6" :xs="24" :sm="12" :md="6">
            <div class="feature-item">
              <div class="feature-icon">
                <el-icon :size="32" color="#ee9ca7"><Box /></el-icon>
              </div>
              <div class="feature-text">
                <h4>Easy Returns</h4>
                <p>30-day money back guarantee</p>
              </div>
            </div>
          </el-col>
          <el-col :span="6" :xs="24" :sm="12" :md="6">
            <div class="feature-item">
              <div class="feature-icon">
                <el-icon :size="32" color="#ee9ca7"><Medal /></el-icon>
              </div>
              <div class="feature-text">
                <h4>Premium Quality</h4>
                <p>Handcrafted with care</p>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>
    </section>

    <!-- 热门分类 -->
    <section class="categories-section">
      <div class="container">
        <div class="section-header">
          <div class="section-title-wrapper">
            <span class="section-subtitle">Browse by</span>
            <h2 class="section-title">Categories</h2>
          </div>
          <el-link
            type="primary"
            :underline="'never'"
            class="view-all"
            @click="handleActionsClick(`Collections`)"
          >
            View All <el-icon><ArrowRight /></el-icon>
          </el-link>
        </div>
        <el-row :gutter="24">
          <el-col
            :span="6"
            :xs="24"
            :sm="12"
            :md="6"
            v-for="(cat, index) in categories"
            :key="index"
          >
            <el-card
              class="category-card"
              :body-style="{ padding: '0px' }"
              shadow="hover"
            >
              <div class="category-image">
                <el-image :src="cat.image" fit="cover" class="cat-img" />
                <div class="category-overlay">
                  <el-tag effect="dark" type="info" class="category-count"
                    >{{ cat.count }} items</el-tag
                  >
                </div>
              </div>
              <div class="category-info">
                <h3 class="category-name">{{ cat.name }}</h3>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </section>

    <!-- 热门产品 -->
    <section class="products-section">
      <div class="container">
        <div class="section-header center">
          <span class="section-subtitle">Our Selection</span>
          <h2 class="section-title">Featured Products</h2>
        </div>
        <!-- <div class="filter-tabs">
          <el-radio-group v-model="activeTab" size="large">
            <el-radio-button value="All">All</el-radio-button>
            <el-radio-button value="New">New</el-radio-button>
            <el-radio-button value="Popular">Popular</el-radio-button>
            <el-radio-button value="Sale">Sale</el-radio-button>
          </el-radio-group>
        </div> -->
        <el-row :gutter="30">
          <el-col
            :span="6"
            :xs="24"
            :sm="12"
            :md="6"
            v-for="(product, index) in products"
            :key="index"
          >
            <el-card class="product-card" :body-style="{ padding: '0px' }" shadow="hover">
              <div class="product-image-wrapper">
                <el-image :src="product.image" fit="cover" class="product-img" />
                <ProductTag :tag="product.tag" />
                <div class="product-actions">
                  <el-button
                    circle
                    class="action-btn"
                    :type="favoriteStatusMap[product.id] ? 'danger' : undefined"
                    :icon="Star"
                    :loading="!!favoriteLoadingMap[product.id]"
                    :disabled="!!favoriteLoadingMap[product.id]"
                    @click="addToFavorite(product)"
                  />
                  <el-button
                    circle
                    class="action-btn"
                    :icon="View"
                    @click="viewProductDetail(product)"
                  />
                  <el-button
                    circle
                    type="primary"
                    class="action-btn add-cart"
                    :icon="ShoppingCart"
                    @click="addToCart(product)"
                  />
                </div>
              </div>
              <div class="product-info">
                <h4 class="product-name">{{ product.name }}</h4>
                <div class="product-meta">
                  <span class="product-price">${{ product.price.toFixed(2) }}</span>
                  <span v-if="product.oldPrice" class="product-old-price"
                    >${{ product.oldPrice.toFixed(2) }}</span
                  >
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
        <div class="section-footer">
          <el-button
            size="large"
            plain
            class="btn-outline-dark"
            @click="handleActionsClick(`Shop`)"
            >Load More Products</el-button
          >
        </div>
      </div>
    </section>

    <!-- 促销横幅 -->
    <!-- <section class="promo-section">
      <div class="container">
        <el-row :gutter="24">
          <el-col :span="16" :xs="24" :md="16">
            <el-card
              class="promo-card large"
              :body-style="{ padding: '0px', height: '100%' }"
              shadow="hover"
            >
              <div class="promo-content-wrapper">
                <div class="promo-content">
                  <el-tag effect="plain" type="warning" class="promo-label"
                    >Limited Edition</el-tag
                  >
                  <h3>Artisan<br />Ceramics</h3>
                  <p>Handcrafted by master artisans</p>
                  <el-link
                    type="primary"
                    :underline="'never'"
                    class="promo-link"
                    @click="handleActionsClick(`Shop`)"
                  >
                    Discover Now <el-icon><ArrowRight /></el-icon>
                  </el-link>
                </div>
                <div class="promo-image">
                  <el-image
                    src="https://images.unsplash.com/photo-1578749556568-bc2c40e68b61?w=600&h=700&fit=crop"
                    fit="cover"
                  />
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="8" :xs="24" :md="8">
            <el-card
              class="promo-card"
              :body-style="{ padding: '0px', height: '100%' }"
              shadow="hover"
            >
              <div class="promo-content-wrapper">
                <div class="promo-content small">
                  <el-tag effect="plain" type="success" class="promo-label"
                    >New Arrival</el-tag
                  >
                  <h3>Wooden<br />Decor</h3>
                  <el-link
                    type="primary"
                    :underline="'never'"
                    class="promo-link"
                    @click="handleActionsClick(`Shop`)"
                  >
                    Shop Now <el-icon><ArrowRight /></el-icon>
                  </el-link>
                </div>
                <div class="promo-image">
                  <el-image
                    src="https://images.unsplash.com/photo-1515488042361-ee00e0ddd4e4?w=400&h=500&fit=crop"
                    fit="cover"
                  />
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </section> -->

    <!-- 限时优惠 -->
    <!-- <section class="flash-sale-section">
      <div class="container">
        <div class="flash-sale-content">
          <div class="flash-image">
            <el-image
              src="https://images.unsplash.com/photo-1578500494198-246f612d3b3d?w=600&h=700&fit=crop"
              fit="cover"
              class="flash-img"
            />
          </div>
          <div class="flash-info">
            <el-tag effect="dark" type="danger" class="flash-label">Flash Sale</el-tag>
            <h2 class="flash-title">Abstract Folded Pots</h2>
            <p class="flash-description">
              Elevate your space with our signature collection of handcrafted ceramic
              pots. Each piece is uniquely shaped and glazed by skilled artisans.
            </p>
            <div class="flash-price">
              <span class="current-price">$39.00</span>
              <span class="old-price">$49.00</span>
            </div>
            <div class="countdown">
              <el-statistic :value="countdown.days" title="Days" class="countdown-item" />
              <el-statistic
                :value="countdown.hours"
                title="Hours"
                class="countdown-item"
              />
              <el-statistic
                :value="countdown.minutes"
                title="Mins"
                class="countdown-item"
              />
              <el-statistic
                :value="countdown.seconds"
                title="Secs"
                class="countdown-item"
              />
            </div>
            <el-button
              type="primary"
              size="large"
              class="btn-gradient"
              @click="handleActionsClick(`Shop`)"
              >Shop Now</el-button
            >
          </div>
        </div>
      </div>
    </section> -->

    <!-- 品牌理念 -->
    <section class="about-section">
      <div class="container">
        <div class="about-content">
          <div class="about-text">
            <span class="section-subtitle">Our Story</span>
            <h2 class="section-title">Crafted with Passion</h2>
            <p>
              At Ninico, we believe that every home deserves beautiful, handcrafted pieces
              that tell a story. Our curated collection brings together talented artisans
              from around the world, each piece reflecting hours of dedicated
              craftsmanship.
            </p>
            <p>
              From the initial sketch to the final polish, we ensure every item meets our
              exacting standards of quality and design.
            </p>
            <el-link
              type="primary"
              :underline="'never'"
              class="text-link"
              @click="handleActionsClick(`About`)"
            >
              Learn More About Us <el-icon><ArrowRight /></el-icon>
            </el-link>
          </div>
          <div class="about-images">
            <div class="about-image main">
              <el-image
                src="https://images.unsplash.com/photo-1459411552884-841db9b3cc2a?w=500&h=600&fit=crop"
                fit="cover"
              />
            </div>
            <div class="about-image secondary">
              <el-image
                src="https://images.unsplash.com/photo-1565193566173-7a0ee3dbe261?w=400&h=500&fit=crop"
                fit="cover"
              />
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- 订阅区域 -->
    <section class="newsletter-section">
      <div class="container">
        <div class="newsletter-content">
          <div class="newsletter-text">
            <h2>Join Our Community</h2>
            <p>
              Subscribe to receive exclusive offers, early access to new collections, and
              styling tips.
            </p>
          </div>
          <el-form class="newsletter-form" @submit.prevent="handleSubscribe">
            <el-input
              v-model="email"
              placeholder="Enter your email address"
              size="large"
              class="newsletter-input"
            />
            <el-button
              type="primary"
              size="large"
              class="btn-dark"
              :loading="subscribeLoading"
              @click="handleSubscribe"
              >Subscribe</el-button
            >
          </el-form>
        </div>
      </div>
    </section>

    <!-- 页脚组件 -->
    <Footer />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from "vue";
import {
  Search,
  User,
  Star,
  ShoppingCart,
  Clock,
  Lock,
  Box,
  Medal,
  ArrowRight,
  View,
} from "@element-plus/icons-vue";
import NavBar from "@/components/NavBar.vue";
import Footer from "@/components/Footer.vue";
import TopBar from "@/components/TopBar.vue";
import ProductTag from "@/components/ProductTag.vue";
import { ElMessage } from "element-plus";
import { useRouter, useRoute } from "vue-router";
const router = useRouter();
import { subscribeMail, addFavoriteProduct, isFavoritedProduct } from "@/api/user";
import request from "@/utils/request";
import {
  type HotProductParams,
  type HotProductListResponse,
  type HotCategoryParams,
  getHotProductsList,
  getHotCategoryList,
} from "@/api/product";

// console.log("Home component mounted - starting initialization");

const activeMenu = ref("1");
const activeTab = ref("All");
const email = ref("");
const subscribeLoading = ref(false);

// 轮播图数据
const slides = ref([
  {
    id: 1,
    subtitle: "New Collection 2024",
    title: "Handcrafted",
    subtitleText: "Artisan Decor",
    description:
      "Discover our curated selection of handmade home accessories,<br/>crafted with passion and attention to detail.",
    image:
      // "https://images.unsplash.com/photo-1616486338812-3dadae4b4ace?w=800&h=1000&fit=crop",
      "/assets/banner/photo-banner-Handcrafted.jpg",
  },
  {
    id: 2,
    subtitle: "Limited Edition",
    title: "Exclusive Designs",
    subtitleText: "Unique Pieces",
    description:
      "Explore our limited edition collection of handcrafted home decor,<br/>each piece made with exceptional craftsmanship.",
    image:
      // "https://images.unsplash.com/photo-1578749556568-bc2c40e68b61?w=800&h=1000&fit=crop",
      "/assets/banner/photo-banner-Exclusive Designs.jpg",
  },
  {
    id: 3,
    subtitle: "Seasonal Sale",
    title: "Summer Collection",
    subtitleText: "Up to 50% Off",
    description:
      "Refresh your home with our summer collection,<br/>featuring bright colors and natural materials.",
    image:
      // "https://images.unsplash.com/photo-1515488042361-ee00e0ddd4e4?w=800&h=1000&fit=crop",
      "/assets/banner/photo-banner-Summer Collection.jpg",
  },
]);

const activeSlide = ref(0);
let slideInterval: number | null = null;

// 搜索功能
const isSearchActive = ref(false);
const searchQuery = ref("");
const searchInputRef = ref<HTMLInputElement | null>(null);

const toggleSearch = () => {
  isSearchActive.value = !isSearchActive.value;
  if (isSearchActive.value) {
    // 延迟聚焦，等待输入框渲染完成
    setTimeout(() => {
      searchInputRef.value?.focus();
    }, 100);
  }
};

const closeSearch = () => {
  // 延迟关闭，避免点击时立即关闭
  setTimeout(() => {
    isSearchActive.value = false;
    searchQuery.value = "";
  }, 200);
};

const handleSearch = () => {
  if (searchQuery.value.trim()) {
    // 这里可以添加搜索逻辑，比如路由跳转或调用API
    console.log("Searching for:", searchQuery.value);
    // 示例：可以跳转到搜索结果页
    // router.push({ path: '/search', query: { q: searchQuery.value } })
  }
};

const handleSubscribe = async () => {
  const emailValue = email.value.trim();
  const emailReg = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

  if (!emailValue) {
    ElMessage.warning("请输入邮箱地址");
    return;
  }

  if (!emailReg.test(emailValue)) {
    ElMessage.warning("邮箱格式不正确");
    return;
  }

  if (subscribeLoading.value) return;

  try {
    subscribeLoading.value = true;
    const response: any = await subscribeMail({ email: emailValue });
    if (response?.statusCodeValue === 200 || response?.statusCode === "OK") {
      ElMessage.success(response?.body || "订阅成功");
      email.value = "";
      return;
    }
    ElMessage.error(response?.body || "订阅失败");
  } catch (error: any) {
    ElMessage.error(error?.response?.data?.body || error?.message || "订阅失败");
  } finally {
    subscribeLoading.value = false;
  }
};

const handleActionsClick = (routePtah: string) => {
  router.push(`/${routePtah.toLowerCase()}`);
};

// 查看商品详情
const viewProductDetail = (product: any) => {
  window.open(`/product/${product.id}`, "_blank");
};

// 添加商品到购物车
const addToCart = (product: any) => {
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

// 收藏商品
const addToFavorite = (product: any) => {
  const token = localStorage.getItem("token");
  if (!token) {
    ElMessage.warning("请先登录后再收藏商品");
    window.location.href = "/login";
    return;
  }

  const productId = Number(product.id);
  if (!productId) {
    ElMessage.error("商品信息异常，无法收藏");
    return;
  }

  if (favoriteLoadingMap.value[productId]) return;

  if (favoriteStatusMap.value[productId]) {
    ElMessage.info("该商品已收藏");
    return;
  }

  favoriteLoadingMap.value[productId] = true;

  addFavoriteProduct({ productId })
    .then((response: any) => {
      if (response && (response.statusCode === "OK" || response.statusCodeValue === 200)) {
        favoriteStatusMap.value[productId] = true;
        ElMessage.success("收藏成功");
        window.dispatchEvent(new CustomEvent("favorite-changed"));
      } else {
        ElMessage.error("收藏失败");
      }
    })
    .catch((error: any) => {
      console.error("收藏商品失败:", error);
      const msg = error?.response?.data?.body || error?.message || "收藏失败";
      if (String(msg).includes("已收藏")) {
        favoriteStatusMap.value[productId] = true;
        ElMessage.info("该商品已收藏");
      } else {
        ElMessage.error(msg);
      }
    })
    .finally(() => {
      favoriteLoadingMap.value[productId] = false;
    });
};

const categories = ref<any[]>([]);

// 热门分类列表
const getHotCategories = async () => {
  try {
    const params: HotCategoryParams = {
      pageNum: 1,
      pageSize: 4,
      sortBy: "sales",
      topProductLimit: 1,
    };

    const response = await getHotCategoryList(params);

    if (response.statusCodeValue === 200 && response.body?.records) {
      categories.value = response.body.records.map((item: any) => {
        const productImage =
          item.hotProducts && item.hotProducts.length > 0 && item.hotProducts[0].mainImage
            ? `${import.meta.env.VITE_IMG_BASE_URL || ""}${item.hotProducts[0].mainImage}`
            : "";
        const categoryIcon = item.icon
          ? `${import.meta.env.VITE_IMG_BASE_URL || ""}${item.icon}`
          : "";

        return {
          id: item.id,
          name: item.name,
          count: item.productCount || 0,
          // 需求：分类图优先展示该分类下热门商品图
          image: productImage || categoryIcon,
        };
      });
    } else {
      console.error("获取热门分类失败:", response);
    }
  } catch (error) {
    console.error("获取热门分类异常:", error);
  }
};

interface Products {
  name: string,
  price: number,
    oldPrice: number | null,
    tag: string,
    image: string,
}

// const products = ref([
//   {
//     name: "Ceramic Vase - Sand",
//     price: 89.0,
//     oldPrice: null,
//     tag: "New",
//     image:
//       "https://images.unsplash.com/photo-1578500494198-246f612d3b3d?w=400&h=500&fit=crop",
//   },
//   {
//     name: "Wooden Bowl Set",
//     price: 65.0,
//     oldPrice: 85.0,
//     tag: "Sale",
//     image:
//       "https://images.unsplash.com/photo-1610701596007-11502861dcfa?w=400&h=500&fit=crop",
//   },
//   {
//     name: "Handwoven Basket",
//     price: 45.0,
//     oldPrice: null,
//     tag: null,
//     image:
//       "https://images.unsplash.com/photo-1595408076683-5d0c523c0381?w=400&h=500&fit=crop",
//   },
//   {
//     name: "Marble Coasters",
//     price: 35.0,
//     oldPrice: null,
//     tag: "New",
//     image:
//       "https://images.unsplash.com/photo-1616486338812-3dadae4b4ace?w=400&h=500&fit=crop",
//   },
//   {
//     name: "Brass Candle Holder",
//     price: 78.0,
//     oldPrice: null,
//     tag: null,
//     image:
//       "https://images.unsplash.com/photo-1602825269849-11b8b234b04a?w=400&h=500&fit=crop",
//   },
//   {
//     name: "Linen Throw Pillow",
//     price: 52.0,
//     oldPrice: 68.0,
//     tag: "Sale",
//     image:
//       "https://images.unsplash.com/photo-1584100936595-c0654b55a2e2?w=400&h=500&fit=crop",
//   },
//   {
//     name: "Terracotta Planter",
//     price: 42.0,
//     oldPrice: null,
//     tag: null,
//     image:
//       "https://images.unsplash.com/photo-1485955900006-10f4d324d411?w=400&h=500&fit=crop",
//   },
//   {
//     name: "Woven Wall Hanging",
//     price: 120.0,
//     oldPrice: null,
//     tag: "New",
//     image:
//       "https://images.unsplash.com/photo-1528578577235-b963df6db908?w=400&h=500&fit=crop",
//   },
// ]);
const products = ref<any[]>([]);
const favoriteStatusMap = ref<Record<number, boolean>>({});
const favoriteLoadingMap = ref<Record<number, boolean>>({});

const syncFavoriteStatus = async (list: any[]) => {
  if (!localStorage.getItem("token")) return;

  await Promise.all(
    list.map(async (product) => {
      const productId = Number(product.id);
      if (!productId || favoriteStatusMap.value[productId] !== undefined) return;

      try {
        const response: any = await isFavoritedProduct({ productId });
        if (response?.statusCode === "OK" || response?.statusCodeValue === 200) {
          favoriteStatusMap.value[productId] = !!response?.body?.favorited;
        }
      } catch {
        favoriteStatusMap.value[productId] = false;
      }
    })
  );
};

// 热门商品列表
const getHotProducts = async () => {
  // 调用API获取热门商品数据
  // const response = await fetch('/api/hot-products');
  // const response = await request<Products>({
  // });

  try {
    const params: HotProductParams = {
      limit: 8,
    };

    const response = await getHotProductsList(params);
    console.log("获取热门商品：{}", response);

    if(response.statusCodeValue === 200) {
      const data: HotProductListResponse = response.body as HotProductListResponse;
      console.log("获取热门商品成功data：{}", data);

      products.value = data.hotProducts.map((item: any) => ({
        id: item.productId,          // 适配后端字段
        name: item.productName,      // 适配后端字段
        price: item.price,
        oldPrice: item.originalPrice || null, // 后端没有则设为 null
        tag: "",                     // 暂时设为空字符串，避免组件报错
        image: `${import.meta.env.VITE_IMG_BASE_URL || ''}${item.mainImage}`, // 拼接图片路径
      }));

      await syncFavoriteStatus(products.value);
    } else {
      console.error("Failed to fetch hot products:", response);
    }
  } catch (err: any) {

  }
};

// 倒计时
const countdown = ref({
  days: 2,
  hours: 18,
  minutes: 45,
  seconds: 30,
});

let countdownInterval: number | null = null;

// 轮播图方法
const nextSlide = () => {
  activeSlide.value = (activeSlide.value + 1) % slides.value.length;
};

const prevSlide = () => {
  activeSlide.value = (activeSlide.value - 1 + slides.value.length) % slides.value.length;
};

const goToSlide = (index: number) => {
  activeSlide.value = index;
};

onMounted(() => {
  console.log("Home component onMounted - all data initialized");
  // 获取热门商品列表
  getHotProducts();
  // 获取热门分类列表
  getHotCategories();
  // 启动倒计时
  countdownInterval = window.setInterval(() => {
    if (countdown.value.seconds > 0) {
      countdown.value.seconds--;
    } else {
      countdown.value.seconds = 59;
      if (countdown.value.minutes > 0) {
        countdown.value.minutes--;
      } else {
        countdown.value.minutes = 59;
        if (countdown.value.hours > 0) {
          countdown.value.hours--;
        } else {
          countdown.value.hours = 23;
          if (countdown.value.days > 0) {
            countdown.value.days--;
          }
        }
      }
    }
  }, 1000);

  // 启动自动轮播
  slideInterval = window.setInterval(() => {
    nextSlide();
  }, 5000);

  console.log("Home component onMounted - intervals started");
});

onUnmounted(() => {
  if (countdownInterval) {
    clearInterval(countdownInterval);
  }
  if (slideInterval) {
    clearInterval(slideInterval);
  }
});
</script>

<style scoped lang="scss">
@use './styles/index.scss';
</style>
