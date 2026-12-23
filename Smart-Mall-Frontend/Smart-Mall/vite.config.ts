import { fileURLToPath, URL } from 'node:url'

import { defineConfig, loadEnv } from 'vite';
import vue from '@vitejs/plugin-vue'
import vueDevTools from 'vite-plugin-vue-devtools'
import path from 'path'

// 引入按需引入插件
import AutoImport from 'unplugin-auto-import/vite'
import Components from 'unplugin-vue-components/vite'
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'

// https://vite.dev/config/
export default defineConfig(({ mode }) => {

  const env = loadEnv(mode, process.cwd(), 'VITE_');

  return {
    plugins: [
      vue(),
      vueDevTools(),
      // 自动导入Element Plus API
      AutoImport({
        resolvers: [ElementPlusResolver()],// 解析Element Plus
        // 自动导入Vue/Element Plus的API，无需手动import
        imports: [
          'vue', 
          'vue-router', 
          'pinia', 
          // 'element-plus' // 外部直接引用会报错
        ],
        dts: 'src/auto-imports.d.ts' // 生成类型声明文件，解决TS报错
      }),
      // 自动注册Element Plus组件
      Components({
        resolvers: [ElementPlusResolver()],
        dts: 'src/components.d.ts' // 生成组件声明文件
      })
    ],
    resolve: {
      alias: {
        '@': fileURLToPath(new URL('./src', import.meta.url))
      },
    },
    css: {
      preprocessorOptions: {
        scss: {
          additionalData: `
            @use "@/styles/variables.scss" as *;
            @use "@/styles/mixins.scss" as *;
          `,
        },
      },
    },
    server: {
      proxy: {
        '/auth': {
          target: env.VITE_API_BASE_URL,
          changeOrigin: true
        },
        '/user': {
          target: env.VITE_API_BASE_URL,
          changeOrigin: true
        },
        '/product/create': {
          target: env.VITE_API_BASE_URL,
          changeOrigin: true,
          secure: false
        },
        '/product/modify': {
          target: env.VITE_API_BASE_URL,
          changeOrigin: true,
          secure: false
        },
        '/product/category': {
          target: env.VITE_API_BASE_URL,
          changeOrigin: true,
          secure: false
        },
        '/product/tree-category': {
          target: env.VITE_API_BASE_URL,
          changeOrigin: true,
          secure: false
        },
        '/product': {
          target: env.VITE_API_BASE_URL,
          changeOrigin: true,
          // 只代理API请求，不代理前端路由
          bypass: (req, res, proxyOptions) => {
            const url = req.url || ''
            if(url === '/conditions-a' || url.startsWith('/conditions-a') ||
            url === '/category' || url.startsWith('/category')){
              return undefined;
            } 
            // 如果是前端路由请求（如 /product/123），返回index.html由前端处理
            if (url.match(/^\/product\/[a-zA-Z0-9]+$/) || url.match(/^\/product\/[a-zA-Z0-9]+\//)) {
              return '/index.html'
            }
            // 其他请求由后端处理
            return undefined
          }
        },
        '/merchant/product/detail': {
          target: env.VITE_API_BASE_URL,
          changeOrigin: true,
          secure: false
        },
        '/merchant/order/detail': {
          target: env.VITE_API_BASE_URL,
          changeOrigin: true,
          secure: false
        },
        '/merchant/dashboard/summary': {
          target: env.VITE_API_BASE_URL,
          changeOrigin: true,
          secure: false
        },
        '/merchant/dashboard/sales-overview': {
          target: env.VITE_API_BASE_URL,
          changeOrigin: true,
          secure: false
        },
        '/merchant/dashboard/todo-counts': {
          target: env.VITE_API_BASE_URL,
          changeOrigin: true,
          secure: false
        },
        '/merchant/analytics/sales-by-category': {
          target: env.VITE_API_BASE_URL,
          changeOrigin: true,
          secure: false
        },
        '/merchant/analytics/top-selling-products': {
          target: env.VITE_API_BASE_URL,
          changeOrigin: true,
          secure: false
        },
        '/merchant/analytics/recent-sales': {
          target: env.VITE_API_BASE_URL,
          changeOrigin: true,
          secure: false
        },
        '/product-det': {
          target: env.VITE_API_BASE_URL,
          changeOrigin: true
        },
        '/cart': {
          target: env.VITE_API_BASE_URL,
          changeOrigin: true
        },
        '/recommend': {
          target: env.VITE_API_BASE_URL,
          changeOrigin: true
        },
        '/merchant/products': {
          target: env.VITE_API_BASE_URL,
          changeOrigin: true,
          secure: false,
          bypass: (req) => {
            const accept = req.headers.accept || ''
            if (typeof accept === 'string' && accept.includes('text/html')) {
              return '/index.html'
            }
            return undefined
          }
        },
        '/merchant/product/customers': {
          target: env.VITE_API_BASE_URL,
          changeOrigin: true,
          secure: false
        },
        '/order/list': {
          target: env.VITE_API_BASE_URL,
          changeOrigin: true,
          secure: false
        },
        '/order/details': {
          target: env.VITE_API_BASE_URL,
          changeOrigin: true,
          secure: false
        },
        '/order/pay': {
          target: env.VITE_API_BASE_URL,
          changeOrigin: true,
          secure: false
        },
        '/order/confirmReceipt': {
          target: env.VITE_API_BASE_URL,
          changeOrigin: true,
          secure: false
        },
        '/order/merchantOrderList': {
          target: env.VITE_API_BASE_URL,
          changeOrigin: true,
          secure: false
        },
        '/order/ship': {
          target: env.VITE_API_BASE_URL,
          changeOrigin: true,
          secure: false
        },
        '/order/adminOrderList': {
          target: env.VITE_API_BASE_URL,
          changeOrigin: true,
          secure: false
        }
      }
    },
  }
});

