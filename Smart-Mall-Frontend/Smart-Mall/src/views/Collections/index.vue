<template>
  <div class="collections-page">
    <!-- 顶部欢迎条 -->
    <TopBar />

    <!-- 导航栏组件 -->
    <NavBar />

    <!-- 页面标题 -->
    <!-- <section class="page-header">
      <div class="container">
        <h1 class="page-title">Collections</h1>
        <div class="breadcrumb">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item><a href="/">Home</a></el-breadcrumb-item>
            <el-breadcrumb-item>Collections</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
      </div>
    </section> -->

    <!-- 集合展示区域 -->
    <section class="collections-section">
      <div class="container">
        <!-- 主要集合 -->
        <div class="main-collection">
          <el-row :gutter="30">
            <el-col :span="12">
              <div class="collection-card featured">
                <el-image 
                  src="/assets/banner/photo-banner-Summer%20Collection.jpg" 
                  fit="cover" 
                  class="collection-image"
                />
                <div class="collection-overlay">
                  <h3 class="collection-title">Summer Collection 2024</h3>
                  <p class="collection-description">Discover our latest summer designs</p>
                  <el-button type="primary" size="large" class="btn-outline" @click="goMainCollection('summer')">Shop Now</el-button>
                </div>
              </div>
            </el-col>
            <el-col :span="12">
              <div class="collection-card featured">
                <el-image 
                  src="/assets/banner/photo-banner-Exclusive%20Designs.jpg" 
                  fit="cover" 
                  class="collection-image"
                />
                <div class="collection-overlay">
                  <h3 class="collection-title">Home Decor</h3>
                  <p class="collection-description">Transform your space with our unique pieces</p>
                  <el-button type="primary" size="large" class="btn-outline" @click="goMainCollection('home-decor')">Explore</el-button>
                </div>
              </div>
            </el-col>
          </el-row>
        </div>

        <!-- 分类集合 -->
        <div class="category-collections">
          <h2 class="section-title">Shop by Category</h2>
          <el-row :gutter="20">
            <el-col :span="6" :xs="12" :sm="6" v-for="category in categories" :key="category.id">
              <div class="category-card">
                <el-image 
                  :src="category.image" 
                  fit="cover" 
                  class="category-image"
                />
                <div class="category-content">
                  <h4 class="category-name">{{ category.name }}</h4>
                  <span class="category-count">{{ category.count }} items</span>
                  <el-button type="text" class="view-btn">View Collection</el-button>
                </div>
              </div>
            </el-col>
          </el-row>
        </div>

        <!-- 特色产品 -->
        <div class="featured-products">
          <h2 class="section-title">Featured Products</h2>
          <el-row v-if="featuredLoading" :gutter="30">
            <el-col :span="6" :xs="24" :sm="12" :md="6" v-for="n in 4" :key="n">
              <el-card class="product-card" :body-style="{ padding: '0px' }" shadow="never">
                <el-skeleton animated>
                  <template #template>
                    <el-skeleton-item variant="image" style="width: 100%; height: 280px" />
                    <div style="padding: 16px">
                      <el-skeleton-item variant="text" style="width: 70%; height: 20px" />
                      <el-skeleton-item variant="text" style="width: 50%; margin-top: 10px" />
                    </div>
                  </template>
                </el-skeleton>
              </el-card>
            </el-col>
          </el-row>

          <div v-else-if="featuredError" class="featured-state">
            <el-result icon="error" title="Featured Products 加载失败" :sub-title="featuredError">
              <template #extra>
                <el-button type="primary" @click="retryFetchFeaturedProducts">重试</el-button>
              </template>
            </el-result>
          </div>

          <div v-else-if="featuredProducts.length === 0" class="featured-state">
            <el-empty description="暂无特色商品" />
          </div>

          <el-row v-else :gutter="30">
            <el-col :span="6" :xs="24" :sm="12" :md="6" v-for="(product, index) in featuredProducts" :key="product.id">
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
        </div>
      </div>
    </section>

    <!-- 底部区域 -->
    <Footer />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Star, View, ShoppingCart } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import NavBar from '@/components/NavBar.vue'
import Footer from '@/components/Footer.vue'
import TopBar from '@/components/TopBar.vue'
import ProductTag from '@/components/ProductTag.vue'
import { addFavoriteProduct, isFavoritedProduct } from '@/api/user'
import {
  type HotProductParams,
  type HotProductListResponse,
  type HotCategoryParams,
  getHotProductsList,
  getHotCategoryList,
} from '@/api/product'
import request from '@/utils/request'

const router = useRouter()

// 分类数据
const categories = ref<any[]>([])

// 获取分类数据（Shop by Category）
const fetchCategories = async () => {
  try {
    const params: HotCategoryParams = {
      pageNum: 1,
      pageSize: 4,
      sortBy: 'sales',
      topProductLimit: 1,
    }

    const response = await getHotCategoryList(params)
    if (response.statusCodeValue === 200 && response.body?.records) {
      categories.value = response.body.records.map((item: any) => {
        const productImage = item.hotProducts?.[0]?.mainImage
          ? `${import.meta.env.VITE_IMG_BASE_URL || ''}${item.hotProducts[0].mainImage}`
          : ''
        const categoryIcon = item.icon
          ? `${import.meta.env.VITE_IMG_BASE_URL || ''}${item.icon}`
          : ''

        return {
          id: item.id,
          name: item.name,
          count: item.productCount || 0,
          image: productImage || categoryIcon,
        }
      })
    } else {
      categories.value = []
    }
  } catch (error) {
    console.error('获取分类数据失败:', error)
    categories.value = []
  }
}

// 特色产品数据
const featuredProducts = ref<any[]>([])
const favoriteStatusMap = ref<Record<number, boolean>>({})
const favoriteLoadingMap = ref<Record<number, boolean>>({})
const featuredLoading = ref(false)
const featuredError = ref('')

// 获取热门商品（Featured Products）
const fetchFeaturedProducts = async () => {
  featuredLoading.value = true
  featuredError.value = ''

  try {
    const params: HotProductParams = {
      limit: 4,
    }
    const response = await getHotProductsList(params)

    if (response.statusCodeValue === 200 && response.body) {
      const data: HotProductListResponse = response.body as HotProductListResponse
      const list = data.hotProducts || []

      featuredProducts.value = list.map((item: any) => ({
        id: item.productId,
        name: item.productName,
        price: item.price,
        oldPrice: item.originalPrice || null,
        tag: '',
        image: `${import.meta.env.VITE_IMG_BASE_URL || ''}${item.mainImage || ''}`,
      }))

      if (localStorage.getItem('token')) {
        await syncFavoriteStatus(featuredProducts.value)
      }
    } else {
      featuredProducts.value = []
      featuredError.value = '接口返回异常，请稍后重试'
    }
  } catch (error) {
    console.error('获取特色商品失败:', error)
    featuredProducts.value = []
    featuredError.value = '网络异常或服务不可用'
  } finally {
    featuredLoading.value = false
  }
}

const retryFetchFeaturedProducts = () => {
  fetchFeaturedProducts()
}

// 顶部主视觉按钮跳转
const goMainCollection = (type: 'summer' | 'home-decor') => {
  if (type === 'summer') {
    router.push({ path: '/shop', query: { categoryName: 'Summer' } })
    return
  }

  router.push({ path: '/shop', query: { categoryName: 'Home Decor' } })
}

const syncFavoriteStatus = async (list: any[]) => {
  await Promise.all(
    list.map(async (product) => {
      const productId = Number(product.id)
      if (!productId || favoriteStatusMap.value[productId] !== undefined) return

      try {
        const response: any = await isFavoritedProduct({ productId })
        if (response?.statusCode === 'OK' || response?.statusCodeValue === 200) {
          favoriteStatusMap.value[productId] = !!response?.body?.favorited
        }
      } catch (error) {
        favoriteStatusMap.value[productId] = false
      }
    })
  )
}

// 查看商品详情
const viewProductDetail = (product: any) => {
  window.open(`/product/${product.id}`, '_blank')
}

// 添加商品到购物车
const addToCart = (product: any) => {
  request({
    url: '/cart/add',
    method: 'post',
    data: {
      productId: product.id,
      productSku: 'pro',
      quantity: 1,
      selected: 1,
    },
  })
    .then((response: any) => {
      if (response && (response.statusCode === 'OK' || response.statusCodeValue === 200)) {
        ElMessage.success('商品已添加到购物车')
        window.dispatchEvent(new CustomEvent('cart-changed'))
      } else {
        ElMessage.error('添加商品到购物车失败')
      }
    })
    .catch((error: any) => {
      console.error('添加商品到购物车失败:', error)
      ElMessage.error('添加商品到购物车失败')
    })
}

// 收藏商品
const addToFavorite = (product: any) => {
  const token = localStorage.getItem('token')
  if (!token) {
    ElMessage.warning('请先登录后再收藏商品')
    window.location.href = '/login'
    return
  }

  const productId = Number(product.id)
  if (!productId) {
    ElMessage.error('商品信息异常，无法收藏')
    return
  }

  if (favoriteLoadingMap.value[productId]) return

  if (favoriteStatusMap.value[productId]) {
    ElMessage.info('该商品已收藏')
    return
  }

  favoriteLoadingMap.value[productId] = true

  addFavoriteProduct({ productId })
    .then((response: any) => {
      if (response && (response.statusCode === 'OK' || response.statusCodeValue === 200)) {
        favoriteStatusMap.value[productId] = true
        ElMessage.success('收藏成功')
        window.dispatchEvent(new CustomEvent('favorite-changed'))
      } else {
        ElMessage.error('收藏失败')
      }
    })
    .catch((error: any) => {
      console.error('收藏商品失败:', error)
      const msg = error?.response?.data?.body || error?.message || '收藏失败'
      if (String(msg).includes('已收藏')) {
        favoriteStatusMap.value[productId] = true
        ElMessage.info('该商品已收藏')
      } else {
        ElMessage.error(msg)
      }
    })
    .finally(() => {
      favoriteLoadingMap.value[productId] = false
    })
}

onMounted(() => {
  fetchCategories()
  fetchFeaturedProducts()
})
</script>

<style scoped lang="scss">
@use './styles/index.scss';
</style>