<template>
  <div class="star-page">
    <!-- 顶部欢迎条 -->
    <TopBar />

    <!-- 导航栏组件 -->
    <NavBar />

    <!-- 页面标题 -->
    <section class="page-header">
      <div class="container">
        <h1 class="page-title">My Wishlist</h1>
        <div class="breadcrumb">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item><a href="/">Home</a></el-breadcrumb-item>
            <el-breadcrumb-item>My Wishlist</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
      </div>
    </section>

    <!-- 收藏商品展示区域 -->
    <section class="star-section">
      <div class="container">
        <!-- 空状态 -->
        <div v-if="wishlistProducts.length === 0" class="empty-state">
          <el-empty 
            description="Your wishlist is empty"
            :image-size="200"
          >
            <el-button type="primary" class="shop-now-btn">Start Shopping</el-button>
          </el-empty>
        </div>

        <!-- 收藏商品列表 -->
        <div v-else class="wishlist-products">
          <!-- 过滤和排序 -->
          <div class="filter-sort">
            <div class="filter-tabs">
              <el-radio-group v-model="activeFilter" size="large">
                <el-radio-button label="all">All</el-radio-button>
                <el-radio-button label="new">New</el-radio-button>
                <el-radio-button label="sale">Sale</el-radio-button>
              </el-radio-group>
            </div>
            <div class="sort-options">
              <el-select v-model="sortOption" placeholder="Sort by" size="large" class="sort-select">
                <el-option label="Price: Low to High" value="price-asc" />
                <el-option label="Price: High to Low" value="price-desc" />
                <el-option label="Newest" value="newest" />
                <el-option label="Oldest" value="oldest" />
              </el-select>
            </div>
          </div>

          <!-- 商品网格 -->
          <el-row :gutter="30" class="product-grid">
            <el-col :span="6" :xs="24" :sm="12" :md="6" v-for="(product, index) in filteredProducts" :key="product.id">
              <el-card class="product-card" :body-style="{ padding: '0px' }" shadow="hover">
                <!-- 商品图片 -->
                <div class="product-image-wrapper">
                  <el-image :src="product.image" fit="cover" class="product-img" />
                  <ProductTag :tag="product.tag" />
                  <!-- 快速操作 -->
                  <div class="product-actions">
                    <el-button 
                      circle 
                      class="action-btn remove-btn" 
                      :icon="Delete" 
                      :loading="!!cancelLoadingMap[product.productId]"
                      :disabled="!!cancelLoadingMap[product.productId]"
                      @click="removeFromWishlist(product.productId)"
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
                      :loading="!!addCartLoadingMap[product.productId]"
                      :disabled="!!addCartLoadingMap[product.productId]"
                      @click="addToCart(product)"
                    />
                  </div>
                </div>
                <!-- 商品信息 -->
                <div class="product-info">
                  <h4 class="product-name">{{ product.name }}</h4>
                  <div class="product-meta">
                    <span class="product-price">${{ (product.price ?? 0).toFixed(2) }}</span>
                    <span v-if="product.oldPrice" class="product-old-price"
                      >${{ product.oldPrice.toFixed(2) }}</span
                    >
                  </div>
                  <div class="product-rating">
                    <el-rate v-model="product.rating" disabled />
                  </div>
                </div>
              </el-card>
            </el-col>
          </el-row>

          <!-- 分页 -->
          <div class="pagination">
            <el-pagination
              v-model:current-page="currentPage"
              v-model:page-size="pageSize"
              :page-sizes="[8, 16, 24]"
              layout="total, sizes, prev, pager, next, jumper"
              :total="total"
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
            />
          </div>
        </div>
      </div>
    </section>

    <!-- 底部区域 -->
    <Footer />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { Star, View, ShoppingCart, Delete } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import NavBar from '@/components/NavBar.vue'
import Footer from '@/components/Footer.vue'
import TopBar from '@/components/TopBar.vue'
import ProductTag from '@/components/ProductTag.vue'
import { getMyFavoritePage, cancelFavoriteProduct } from '@/api/user'
import request from '@/utils/request'

const router = useRouter()

// 收藏商品数据
const wishlistProducts = ref<any[]>([])
const total = ref(0)
const cancelLoadingMap = ref<Record<number, boolean>>({})
const addCartLoadingMap = ref<Record<number, boolean>>({})

// 过滤和排序
const activeFilter = ref('all')
const sortOption = ref('newest')
const currentPage = ref(1)
const pageSize = ref(8)

const getProductImage = (url?: string) => {
  if (!url) return ''
  if (url.startsWith('http://') || url.startsWith('https://')) return url
  return `${import.meta.env.VITE_IMG_BASE_URL || ''}${url}`
}

const loadMyFavoritePage = async () => {
  try {
    const response: any = await getMyFavoritePage({
      pageNum: currentPage.value,
      pageSize: pageSize.value,
    })

    if (response?.statusCode === 'OK' || response?.statusCodeValue === 200) {
      const body = response.body || {}
      const records = body.records || []
      wishlistProducts.value = records.map((item: any) => ({
        id: item.id,
        favoriteId: item.id,
        productId: item.productId,
        name: item.productName,
        image: getProductImage(item.productImage),
        price: item.price ?? 0,
        oldPrice: item.originalPrice ?? null,
        tag: item.originalPrice && item.originalPrice > item.price ? 'Sale' : 'New',
        rating: 5,
        addedDate: item.createTime,
        createTime: item.createTime,
      }))
      total.value = body.total || 0
    }
  } catch (error: any) {
    console.error('加载我的收藏失败:', error)
    ElMessage.error(error?.response?.data?.body || error?.message || '加载收藏失败')
  }
}

// 过滤商品
const filteredProducts = computed(() => {
  let products = [...wishlistProducts.value]
  
  // 应用过滤
  if (activeFilter.value === 'new') {
    products = products.filter(product => product.tag === 'New')
  } else if (activeFilter.value === 'sale') {
    products = products.filter(product => product.tag === 'Sale')
  }
  
  // 应用排序
  switch (sortOption.value) {
    case 'price-asc':
      products.sort((a, b) => a.price - b.price)
      break
    case 'price-desc':
      products.sort((a, b) => b.price - a.price)
      break
    case 'newest':
      products.sort((a, b) => new Date(b.addedDate).getTime() - new Date(a.addedDate).getTime())
      break
    case 'oldest':
      products.sort((a, b) => new Date(a.addedDate).getTime() - new Date(b.addedDate).getTime())
      break
  }
  
  return products
})

// 从收藏中移除商品
const removeFromWishlist = async (productId: number) => {
  if (!productId) {
    ElMessage.error('商品信息异常，无法取消收藏')
    return
  }

  if (cancelLoadingMap.value[productId]) return
  cancelLoadingMap.value[productId] = true

  try {
    const response: any = await cancelFavoriteProduct({ productId })
    if (response?.statusCode === 'OK' || response?.statusCodeValue === 200) {
      ElMessage.success(response?.body || '取消收藏成功')
      window.dispatchEvent(new CustomEvent('favorite-changed'))
      await loadMyFavoritePage()
      return
    }
    ElMessage.error(response?.body || '取消收藏失败')
  } catch (error: any) {
    console.error('取消收藏失败:', error)
    const msg = error?.response?.data?.body || error?.message || '取消收藏失败'
    if (String(msg).includes('未收藏') || String(msg).includes('不存在')) {
      ElMessage.info('该商品已不在收藏列表')
      window.dispatchEvent(new CustomEvent('favorite-changed'))
      await loadMyFavoritePage()
    } else {
      ElMessage.error(msg)
    }
  } finally {
    cancelLoadingMap.value[productId] = false
  }
}

const handleSizeChange = (size: number) => {
  pageSize.value = size
  currentPage.value = 1
  loadMyFavoritePage()
}

const handleCurrentChange = (page: number) => {
  currentPage.value = page
  loadMyFavoritePage()
}

const viewProductDetail = (product: any) => {
  const productId = Number(product?.productId)
  if (!productId) {
    ElMessage.error('商品信息异常，无法查看详情')
    return
  }

  const url = router.resolve({ path: `/product/${productId}` }).href
  window.open(url, '_blank')
}

const addToCart = async (product: any) => {
  const productId = Number(product?.productId)
  if (!productId) {
    ElMessage.error('商品信息异常，无法加入购物车')
    return
  }

  if (addCartLoadingMap.value[productId]) return
  addCartLoadingMap.value[productId] = true

  try {
    const response: any = await request({
      url: '/cart/add',
      method: 'post',
      data: {
        productId,
        productSku: 'pro',
        quantity: 1,
        selected: 1,
      },
    })

    if (response?.statusCode === 'OK' || response?.statusCodeValue === 200) {
      ElMessage.success('商品已添加到购物车')
      window.dispatchEvent(new CustomEvent('cart-changed'))
      return
    }

    ElMessage.error('添加商品到购物车失败')
  } catch (error: any) {
    console.error('添加商品到购物车失败:', error)
    ElMessage.error(error?.response?.data?.body || error?.message || '添加商品到购物车失败')
  } finally {
    addCartLoadingMap.value[productId] = false
  }
}

onMounted(() => {
  loadMyFavoritePage()
})
</script>

<style scoped lang="scss">
@use '../styles/Star.scss';
</style>