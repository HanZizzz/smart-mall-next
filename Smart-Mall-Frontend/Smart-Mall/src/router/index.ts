import { createRouter, createWebHistory } from 'vue-router';
import type { RouteRecordRaw } from 'vue-router'; // 类型仅导入
import Home from '@/views/Home/index.vue';
import Shop from '@/views/Shop/index.vue';
import Collections from '@/views/Collections/index.vue';
import Lookbook from '@/views/Lookbook/index.vue';
import About from '@/views/About/index.vue';
import Contact from '@/views/Contact/index.vue';
import ProductDetails from '@/pages/common/ProductDetails.vue';
import Personal from '@/pages/common/Personal.vue';
import Star from '@/pages/common/Star.vue';
import ShoppingCart from '@/pages/common/ShoppingCart.vue';
import Login from '@/pages/common/Login.vue';
import Register from '@/pages/common/Register.vue';
import VerifyEmail from '@/pages/common/VerifyEmail.vue';
import Orders from '@/pages/common/Orders.vue';
import Checkout from '@/pages/common/Checkout.vue';
import Chat from '@/pages/common/Chat.vue';
import AdminLogin from '@/pages/admin/page/Login.vue';
import AdminDashboard from '@/pages/admin/page/Dashboard.vue';
import MerchantLogin from '@/pages/merchant/page/Login.vue';
import MerchantRegister from '@/pages/merchant/page/Register.vue';
import MerchantDashboard from '@/pages/merchant/page/Dashboard.vue';
import MerchantVerifyEmail from '@/pages/merchant/page/VerifyEmail.vue';


// 定义路由规则数组
const routes: Array<RouteRecordRaw> = [
  // 首页路由
  {
    path: '/',          // 访问路径
    name: 'index',       // 路由名称
    component: Home     // 对应页面组件
  },
  {
    path: '/home',
    name: 'Home',
    component: Home
  },
  // 店铺路由
  {
    path: '/shop',
    name: 'Shop',
    component: Shop
  },
  {
    path: '/seckill',
    name: 'Seckill',
    component: () => import('@/views/Seckill/index.vue')
  },
  {
    path: '/collections',
    name: 'Collections',
    component: Collections
  },
  {
    path: '/lookbook',
    name: 'Lookbook',
    component: Lookbook
  },
  // 商品详情页路由
  {
    path: '/product/:id',
    name: 'ProductDetails',
    component: ProductDetails
  },
  // About页面路由
  {
    path: '/about',
    name: 'About',
    component: About
  },
  {
    path: '/contact',
    name: 'Contact',
    component: Contact
  },
  {
    path: '/personal',
    name: 'Personal',
    component: Personal
  },
  {
    path: '/star',
    name: 'Star',
    component: Star
  },
  {
    path: '/shoppingCart',
    name: 'shoppingCart',
    component: ShoppingCart
  },
  {
    path: '/login',
    name: 'Login',
    component: Login
  },
  {
    path: '/register',
    name: 'Register',
    component: Register
  },
  {
    path: '/verify-email',
    name: 'VerifyEmail',
    component: VerifyEmail
  },
  {
    path: '/orders',
    name: 'Orders',
    component: Orders
  },
  {
    path: '/orders/:orderNo/tracking',
    name: 'OrderTracking',
    component: () => import('@/pages/common/OrderTracking.vue')
  },
  {
    path: '/notifications',
    name: 'Notifications',
    component: () => import('@/pages/common/Notifications.vue')
  },
  {
    path: '/checkout',
    name: 'Checkout',
    component: Checkout
  },
  {
    path: '/chat',
    name: 'Chat',
    component: Chat
  },
  {
      path: '/merchant',    
      name: 'Merchant',    
      children: [      
        {
          path: 'login',        
          name: 'MerchantLogin',        
          component: MerchantLogin      
        },
        {
          path: 'register',        
          name: 'MerchantRegister',        
          component: MerchantRegister      
        },
        {
          path: 'verify-email', 
          name: 'MerchantVerifyEmail',        
          component: MerchantVerifyEmail      
        },
        {
          path: 'dashboard',        
          name: 'MerchantDashboard',        
          component: MerchantDashboard      
        },
        {
          path: 'products',
          name: 'MerchantProducts',
          component: () => import('@/pages/merchant/page/Products.vue'),
          meta: { title: '商品管理', icon: 'Goods' }
        },
        {
          path: 'orders',
          name: 'MerchantOrders',
          component: () => import('@/pages/merchant/page/Orders.vue'),
          meta: { title: '订单管理', icon: 'List' }
        },
        {
          path: 'customers',
          name: 'MerchantCustomers',
          component: () => import('@/pages/merchant/page/Customers.vue'),
          meta: { title: '客户管理', icon: 'User' }
        },
        {
          path: 'analytics',
          name: 'MerchantAnalytics',
          component: () => import('@/pages/merchant/page/Analytics.vue'),
          meta: { title: '数据分析', icon: 'DataAnalysis' }
        }
        // {
        //   path: 'settings',
        //   name: 'MerchantSettings',
        //   component: () => import('@/pages/merchant/page/Settings.vue'),
        //   meta: { title: '设置', icon: 'Setting' }
        // }    
      ]  
  },
  {
    path: '/admin',
    name: 'Admin',
    // component: Admin,
    children: [
      {
        path: 'login',  // 子路由 path 不需要前导斜杠，或写完整路径 '/admin/login'
        name: 'AdminLogin',
        component: AdminLogin
      },
      {
        path: 'dashboard',
        name: 'AdminDashboard',
        component: AdminDashboard
      },
      {
        path: 'orders',
        name: 'AdminOrders',
        component: () => import('@/pages/admin/page/Orders.vue'),
        meta: { title: '订单管理', icon: 'List' }
      },
      {
        path: 'products',
        name: 'AdminProducts',
        component: () => import('@/pages/admin/page/Products.vue'),
        meta: { title: '商品管理', icon: 'Goods' }
      },
      {
        path: 'product-skus',
        name: 'AdminProductSkus',
        component: () => import('@/pages/admin/page/ProductSkus.vue'),
        meta: { title: 'SKU 管理', icon: 'Grid' }
      },
      {
        path: 'brands',
        name: 'AdminBrands',
        component: () => import('@/pages/admin/page/Brands.vue'),
        meta: { title: '品牌管理', icon: 'Collection' }
      },
      {
        path: 'activities',
        name: 'AdminActivities',
        component: () => import('@/pages/admin/page/Activities.vue'),
        meta: { title: '营销活动', icon: 'Present' }
      },
      {
        path: 'categories',
        name: 'AdminCategories',
        component: () => import('@/pages/admin/page/Categories.vue'),
        meta: { title: '分类管理', icon: 'List' }
      },
      {
        path: 'users',
        name: 'AdminUsers',
        component: () => import('@/pages/admin/page/Users.vue'),
        meta: { title: '用户管理', icon: 'User' }
      },
      {
        path: 'orders',
        name: 'AdminOrders',
        component: () => import('@/pages/admin/page/Orders.vue'),
        meta: { title: '订单管理', icon: 'ShoppingCart' }
      }
    ]
  }
]

// 白名单：不需要登录就能访问的页面（防止无限重定向）
const whiteList = [
  '/login', 
  '/register', 
  '/verify-email',
  '/lookbook',
  '/admin/login', 
  '/merchant/login', 
  '/merchant/register', 
  '/merchant/verify-email', 
  '/404',
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),// 历史模式（无#）
  // routes: [],
  routes
})

// 路由导航守卫
// router.beforeEach((to, from) => {
//   // console.log('路由导航:', { from: from.path, to: to.path });
//   return true; // 返回true允许导航
// });

router.beforeEach((to, from) => {
  // 访问白名单页面直接放行，避免无限重定向
  if (whiteList.includes(to.path)) return true

  const userToken = !!localStorage.getItem('token')
  const merchantToken = !!localStorage.getItem('merchantToken')
  const adminToken = !!localStorage.getItem('adminToken')

  // 管理员端：只认 adminToken
  if (to.path.startsWith('/admin')) {
    if (!adminToken) return '/admin/login'
    return true
  }

  // 商家端：只认 merchantToken
  if (to.path.startsWith('/merchant')) {
    if (!merchantToken) return '/merchant/login'
    return true
  }

  // 普通用户端：只认 user token
  if (!userToken) return '/login'

  return true
})

router.afterEach((to, from) => {
  // console.log('路由导航完成:', { from: from.path, to: to.path });
});

export default router
