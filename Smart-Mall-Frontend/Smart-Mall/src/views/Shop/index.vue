<template>
  <div class="shop-page">
    <!-- 顶部欢迎条 -->
    <TopBar />

    <!-- 导航栏组件 -->
    <NavBar />

    <!-- 页面标题 -->
    <!-- <section class="page-header">
      <div class="container">
        <h1 class="page-title">Shop</h1>
        <div class="breadcrumb">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item><a href="/">Home</a></el-breadcrumb-item>
            <el-breadcrumb-item>Shop</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
      </div>
    </section> -->

    <!-- 筛选和排序区域 -->
    <section class="filter-section">
      <div class="container">
        <div class="filter-header">
          <div class="result-count">Showing {{ filteredProducts.length }} products</div>
          <div class="sort-options">
            <span>Sort by:</span>
            <el-select v-model="sortOption" size="small" class="sort-select">
              <el-option label="Featured" value="featured" />
              <el-option label="Price: Low to High" value="price-asc" />
              <el-option label="Price: High to Low" value="price-desc" />
              <el-option label="Newest" value="newest" />
            </el-select>
          </div>
        </div>

        <div class="filter-content">
          <!-- 左侧筛选 -->
          <div class="filter-sidebar">
            <!-- 分类筛选 -->
            <div class="filter-group">
              <h3 class="filter-title">Categories</h3>
              <div class="filter-options">
                <el-checkbox-group v-model="selectedCategories">
                  <el-checkbox
                    v-for="category in categories"
                    :key="category.id"
                    :label="category.id"
                  >
                    {{ category.name }}
                  </el-checkbox>
                </el-checkbox-group>
              </div>
            </div>

            <!-- 价格筛选 -->
            <div class="filter-group">
              <h3 class="filter-title">Price Range</h3>
              <div class="price-input-wrapper" style="display: flex; gap: 8px; margin-bottom: 12px; align-items: center;">
                <el-input-number
                  v-model="productParam.min"
                  :min="0"
                  :max="productParam.max"
                  :controls="false"
                  placeholder="Min"
                  style="width: 100%;"
                />
                <span style="color: #909399;">-</span>
                <el-input-number
                  v-model="productParam.max"
                  :min="productParam.min"
                  :controls="false"
                  placeholder="Max"
                  style="width: 100%;"
                />
              </div>
              <div class="price-filter">
                <el-slider
                  v-model="priceRange"
                  range
                  :min="productParam.min"
                  :max="productParam.max"
                  :step="productParam.step"
                  class="price-slider"
                />
                <div class="price-range-display">
                  ${{ priceRange[0] }} - ${{ priceRange[1] }}
                </div>
              </div>
            </div>

            <!-- 标签筛选 -->
            <div class="filter-group">
              <h3 class="filter-title">Tags</h3>
              <div class="filter-tags">
                <el-tag
                  v-for="tag in tags"
                  :key="tag"
                  :class="{ active: selectedTags.includes(tag) }"
                  @click="toggleTag(tag)"
                  class="filter-tag"
                >
                  {{ tag }}
                </el-tag>
              </div>
            </div>

            <!-- 清空筛选 -->
            <el-button type="primary" plain class="clear-filters" @click="clearFilters">
              Clear All Filters
            </el-button>
          </div>

          <!-- 右侧产品列表 -->
          <div class="product-grid">
            <el-row :gutter="30">
              <el-col
                :span="6"
                :xs="24"
                :sm="12"
                :md="6"
                v-for="(product, index) in paginatedProducts"
                :key="product.id"
              >
                <el-card
                  class="product-card"
                  :body-style="{ padding: '0px' }"
                  shadow="hover"
                >
                  <div class="product-image-wrapper">
                    <el-image :src="product.image" fit="cover" class="product-img" />
                    <ProductTag :tag="product.tag" />
                    <div class="product-actions">
                      <el-button
                        circle
                        class="action-btn"
                        :type="favoriteStatusMap[Number(product.id)] ? 'danger' : undefined"
                        :icon="Star"
                        :loading="!!favoriteLoadingMap[Number(product.id)]"
                        :disabled="!!favoriteLoadingMap[Number(product.id)]"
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
                    <h4
                      class="product-name"
                      v-if="(product as any).highlightName"
                      v-html="(product as any).highlightName"
                    />
                    <h4 v-else class="product-name">{{ product.name }}</h4>
                    <div class="product-meta">
                      <span class="product-price"
                        >${{ (product.price ?? 0).toFixed(2) }}</span
                      >
                      <span v-if="product.oldPrice" class="product-old-price"
                        >${{ product.oldPrice.toFixed(2) }}</span
                      >
                    </div>
                  </div>
                </el-card>
              </el-col>
            </el-row>

            <!-- 无产品时的提示 -->
            <div v-if="filteredProducts.length === 0" class="no-products">
              <el-empty description="No products found" />
              <div v-if="searchRecommendations.length" class="search-recommend">
                <h3>Recommended for you</h3>
                <el-row :gutter="20">
                  <el-col
                    v-for="rec in searchRecommendations"
                    :key="rec.id"
                    :span="6"
                    :xs="24"
                    :sm="12"
                  >
                    <el-card shadow="hover" class="product-card" @click="viewProductDetail(rec)">
                      <el-image :src="rec.image" fit="cover" style="height: 160px; width: 100%" />
                      <p>{{ rec.name }}</p>
                      <p>${{ (rec.price ?? 0).toFixed(2) }}</p>
                    </el-card>
                  </el-col>
                </el-row>
              </div>
            </div>

            <!-- 分页 -->
            <div v-if="filteredProducts.length > 0" class="pagination">
              <el-pagination
                v-model:current-page="currentPage"
                v-model:page-size="pageSize"
                :page-sizes="[12, 24, 36]"
                layout="total, sizes, prev, pager, next, jumper"
                :total="filteredProducts.length"
                @size-change="handleSizeChange"
                @current-change="handleCurrentChange"
              />
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- 底部区域 -->
    <Footer />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, reactive, watch } from "vue";
import { useRoute } from "vue-router";
import { Star, View, ShoppingCart } from "@element-plus/icons-vue";
import NavBar from "@/components/NavBar.vue";
import Footer from "@/components/Footer.vue";
import TopBar from "@/components/TopBar.vue";
import ProductTag from "@/components/ProductTag.vue";
import { ElMessage } from "element-plus";
import { queryProducts, type Product, type ProductConditionsParams } from "@/api/product";
import { searchProducts } from "@/api/search";
import { addFavoriteProduct, isFavoritedProduct } from "@/api/user";
import request from "@/utils/request";

const route = useRoute();

// 默认价格区间
type ProductParam = {
  min: number;
  max: number;
  step: number;
};

const productParam = reactive<ProductParam>({
  min: 0,
  max: 100000,
  step: 10,
});

// 分类数据
const categories = ref<any[]>([]);

// 加载分类数据
const loadCategories = async () => {
  try {
    const response = await request.get('/product/category', {
      params: { pageNum: 1, pageSize: 20 }
    }) as any;
    
    if (response && (response.statusCode === 'OK' || response.statusCodeValue === 200)) {
      const records = response.body?.records || response.data?.records || [];
      categories.value = records.map((item: any) => ({
        id: item.name, // 使用纯名称作为前端过滤的匹配值
        name: item.name
      }));
    }
  } catch (error) {
    console.error('加载分类数据失败:', error);
  }
};

// 标签数据
const tags = ref(["New", "Popular", "Sale", "Limited Edition", "Bestseller"]);

// 产品数据 - 从API获取
const products = ref<Product[]>([]);
const searchKeyword = ref("");
const searchRecommendations = ref<Product[]>([]);
const favoriteStatusMap = ref<Record<number, boolean>>({});
const favoriteLoadingMap = ref<Record<number, boolean>>({});


// 加载产品数据（有关键词走 SRCH /product/search）
const mapSort = (opt: string) => {
  switch (opt) {
    case "price-asc": return "price_asc";
    case "price-desc": return "price_desc";
    case "newest": return "newest";
    default: return "relevance";
  }
};

const mapRecord = (item: any) => {
  let imageUrl = "";
  if (item.mainImage) {
    imageUrl = item.mainImage.startsWith("http")
      ? item.mainImage
      : `${import.meta.env.VITE_IMG_BASE_URL}${item.mainImage}`;
  }
  return {
    id: item.id,
    name: item.name,
    highlightName: item.highlightName,
    price: item.price ?? 0,
    oldPrice: item.originalPrice ?? null,
    tag: item.createTime > new Date(Date.now() - 30 * 24 * 60 * 60 * 1000) ? "New" : null,
    category: item.categoryName || "unknown",
    image: imageUrl,
  };
};

const loadProducts = async (keyword = "") => {
  try {
    searchKeyword.value = keyword;
    searchRecommendations.value = [];

    if (keyword) {
      const result = await searchProducts({
        q: keyword,
        pageNum: 1,
        pageSize: 100,
        minPrice: priceRange.value[0],
        maxPrice: priceRange.value[1],
        sort: mapSort(sortOption.value) as any,
      });
      products.value = (result.records || []).map(mapRecord);
      if (products.value.length === 0 && result.recommendations?.length) {
        searchRecommendations.value = result.recommendations.map(mapRecord);
      }
      return;
    }

    const params: ProductConditionsParams = {
      pageNum: 1,
      pageSize: 100,
      minPrice: 0,
      maxPrice: 10000,
    };

    const response = await queryProducts(params);

    if (response.statusCode === "OK" || response.statusCodeValue === 200) {
      const records = response.body?.records || response.data?.records || [];
      products.value = records.map(mapRecord);
    }
  } catch (error) {
    console.error("加载产品数据失败:", error);
  }
};

// 筛选和排序状态
const selectedCategories = ref<string[]>([]);
const priceRange = ref<[number, number]>([productParam.min, productParam.max]);
const selectedTags = ref<string[]>([]);
const sortOption = ref("featured");

onMounted(() => {
  loadCategories();
  const initialKeyword = typeof route.query.q === "string" ? route.query.q.trim() : "";
  loadProducts(initialKeyword);
});

watch(
  () => route.query.q,
  (newQ) => {
    const keyword = typeof newQ === "string" ? newQ.trim() : "";
    currentPage.value = 1;
    loadProducts(keyword);
  }
);

watch(sortOption, () => {
  if (searchKeyword.value) {
    loadProducts(searchKeyword.value);
  }
});

// 分页状态
const currentPage = ref(1);
const pageSize = ref(12);

// 计算过滤后的产品
const filteredProducts = computed(() => {
  let filtered = [...products.value];

  // 按分类筛选
  if (selectedCategories.value.length > 0) {
    filtered = filtered.filter((product) =>
      selectedCategories.value.includes(product.category)
    );
  }

  // 按价格范围筛选
  filtered = filtered.filter((product) => {
    return (product.price ?? 0) >= priceRange.value[0] && (product.price ?? 0) <= priceRange.value[1];
  });

  // 按标签筛选
  if (selectedTags.value.length > 0) {
    filtered = filtered.filter((product) => {
      return selectedTags.value.includes(product.tag as string);
    });
  }

  // 排序
  switch (sortOption.value) {
    case "price-asc":
      filtered.sort((a, b) => (a.price ?? 0) - (b.price ?? 0));
      break;
    case "price-desc":
      filtered.sort((a, b) => (b.price ?? 0) - (a.price ?? 0));
      break;
    case "newest":
      // 假设tag为'New'的是最新产品
      filtered.sort((a, b) => {
        if (a.tag === "New" && b.tag !== "New") return -1;
        if (a.tag !== "New" && b.tag === "New") return 1;
        return 0;
      });
      break;
    case "featured":
    default:
      // 默认排序，保持原始顺序
      break;
  }

  return filtered;
});

// 计算分页后的产品
const paginatedProducts = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value;
  const end = start + pageSize.value;
  return filteredProducts.value.slice(start, end);
});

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

watch(
  () => paginatedProducts.value,
  (list) => {
    syncFavoriteStatus(list as any[]);
  },
  { immediate: true }
);

// 查看商品详情
const viewProductDetail = (product: any) => {
  console.log("查看商品详情:", product);
  // 打开新标签页显示商品详情
  window.open(`/product/${product.id}`, "_blank");
};

// 添加商品到购物车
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

// 方法
const toggleTag = (tag: string) => {
  const index = selectedTags.value.indexOf(tag);
  if (index > -1) {
    selectedTags.value.splice(index, 1);
  } else {
    selectedTags.value.push(tag);
  }
};

const clearFilters = () => {
  selectedCategories.value = [];
  productParam.min = 0;
  productParam.max = 100000;
  priceRange.value = [productParam.min, productParam.max];
  selectedTags.value = [];
  sortOption.value = "featured";
  currentPage.value = 1;
};

const handleSizeChange = (size: number) => {
  pageSize.value = size;
  currentPage.value = 1;
};

const handleCurrentChange = (current: number) => {
  currentPage.value = current;
};
</script>

<style scoped lang="scss">
@use './styles/index.scss';
</style>
