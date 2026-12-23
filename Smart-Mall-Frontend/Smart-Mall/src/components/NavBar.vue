<template>
  <!-- 导航栏 -->
  <header class="header">
    <div class="nav-container header-content">
      <div class="logo">
        <h1>SmartMall</h1>
      </div>

      <!-- 桌面菜单 -->
      <nav class="main-nav">
        <el-menu
          :default-active="activeMenu"
          mode="horizontal"
          :ellipsis="false"
          class="nav-menu"
        >
          <el-menu-item index="1" @click="handleMenuClick('Home')"
            >Home</el-menu-item
          >
          <el-menu-item index="2" @click="handleMenuClick('Shop')"
            >Shop</el-menu-item
          >
          <el-menu-item index="6" @click="handleMenuClick('Seckill')"
            >Flash Sale</el-menu-item
          >
          <el-menu-item index="3" @click="handleMenuClick('Collections')"
            >Collections</el-menu-item
          >
          <el-menu-item index="4" @click="handleMenuClick('About')"
            >About</el-menu-item
          >
          <el-menu-item index="5" @click="handleMenuClick('Contact')"
            >Contact</el-menu-item
          >
        </el-menu>
      </nav>

      <!-- 移动端菜单按钮 -->
      <div class="mobile-menu-toggle" @click="toggleMobileMenu">
        <el-icon :size="20"><Menu /></el-icon>
      </div>

      <div class="header-actions">
        <div class="search-wrapper" :class="{ 'is-active': isSearchActive }">
          <div class="search-box">
            <el-input
              v-model="searchQuery"
              placeholder="Search products..."
              class="search-input"
              size="default"
              clearable
              @blur="closeSearch"
              @keyup.enter="handleSearch"
              ref="searchInputRef"
            >
              <template #prefix>
                <el-icon :size="20"><Search /></el-icon>
              </template>
            </el-input>
          </div>
          <div class="search-toggle" @click="toggleSearch">
            <el-icon :size="20"><Search /></el-icon>
          </div>
        </div>
        <!-- <el-icon class="action-icon" :size="20" @click="handleActionsClick(`Personal`)"
          ><User
        /></el-icon> -->
        <el-dropdown trigger="hover">
          <!--  -->
          <el-icon class="action-icon" :size="20"><User /></el-icon>

          <template #dropdown>
            <el-dropdown-menu>
              <!-- 跳转个人中心 -->
              <el-dropdown-item @click="handleActionsClick(`Personal`)">
                <el-icon><User /></el-icon>
                <span style="margin-left: 6px">个人中心</span>
              </el-dropdown-item>

              <el-dropdown-item divided @click="doLogout">
                <el-icon><SwitchButton /></el-icon>
                <span style="margin-left: 6px">退出登录</span>
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
        <el-badge :value="notifyCount" :hidden="notifyCount === 0" class="action-badge" type="warning">
          <el-icon :size="20" @click="handleActionsClick('Notifications')"
            ><Bell
          /></el-icon>
        </el-badge>
        <el-badge :value="starCount" class="action-badge" type="danger">
          <el-icon :size="20" @click="handleActionsClick(`Star`)"
            ><Star
          /></el-icon>
        </el-badge>
        <el-badge :value="cartCount" class="action-badge" type="danger">
          <el-icon :size="20" @click="handleActionsClick(`ShoppingCart`)"
            ><ShoppingCart
          /></el-icon>
        </el-badge>
      </div>
    </div>

    <!-- 移动端菜单 -->
    <div class="mobile-menu" :class="{ 'is-open': isMobileMenuOpen }">
      <el-menu
        :default-active="activeMenu"
        mode="vertical"
        class="mobile-nav-menu"
      >
        <el-menu-item index="1" @click="isMobileMenuOpen = false"
          >Home</el-menu-item
        >
        <el-menu-item index="2" @click="isMobileMenuOpen = false"
          >Shop</el-menu-item
        >
        <el-menu-item index="3" @click="isMobileMenuOpen = false"
          >Collections</el-menu-item
        >
        <el-menu-item index="4" @click="isMobileMenuOpen = false"
          >About</el-menu-item
        >
        <el-menu-item index="5" @click="isMobileMenuOpen = false"
          >Contact</el-menu-item
        >
      </el-menu>
    </div>
  </header>
</template>

<script setup lang="ts">
import {
  ref,
  ref as refElement,
  computed,
  onMounted,
  onUnmounted,
  watch,
} from "vue";
import {
  Search,
  User,
  Star,
  ShoppingCart,
  Menu,
  Bell,
  SwitchButton,
} from "@element-plus/icons-vue";
import { useRouter, useRoute } from "vue-router";
import { useCounterStore } from "@/stores/counter";
import { useUserInfoStore } from "@/stores/user";
import { fa } from "element-plus/es/locale/index.mjs";
import useStore from "element-plus/es/components/table/src/store/index.mjs";
import { getCartCount, getStarCount } from "@/api/user";
import { getUnreadCount } from "@/api/notification";
import { doLogout } from "@/service/LoginRegisterService";

const router = useRouter();
const route = useRoute();
const userStore = useUserInfoStore();
// 获取当前用户信息
const userInfo = userStore.userInfo;

// 导航状态
const activeMenu = computed(() => {
  const path = route.path;
  switch (path) {
    case "/":
      return "1";
    case "/shop":
      return "2";
    case "/seckill":
      return "6";
    case "/collections":
      return "3";
    case "/about":
      return "4";
    case "/contact":
      return "5";
    default:
      return "1";
  }
});

// 搜索状态
const isSearchActive = ref(false);
const searchQuery = ref("");
const searchInputRef = refElement<HTMLElement>();
const whitelist = ref<string[]>(["Home", "Seckill"]);

// 购物车和收藏数量
const cartCount = ref(0);
const starCount = ref(0);
const notifyCount = ref(0);

// 获取购物车和收藏数量
const fetchCounts = () => {
  if (userInfo.token || localStorage.getItem("token")) {
    getCartCount()
      .then((count) => {
        cartCount.value = count;
      })
      .catch((error) => {
        console.error("获取购物车数量失败:", error);
        cartCount.value = 0;
      });

    getStarCount()
      .then((count) => {
        starCount.value = count;
      })
      .catch((error) => {
        console.error("获取收藏数量失败:", error);
        starCount.value = 0;
      });

    getUnreadCount()
      .then((res) => {
        notifyCount.value = res?.count ?? 0;
      })
      .catch(() => {
        notifyCount.value = 0;
      });
  } else {
    cartCount.value = 0;
    starCount.value = 0;
    notifyCount.value = 0;
  }
};

// 收藏变更后仅刷新收藏红点
const handleFavoriteChanged = () => {
  if (!userInfo.token && !localStorage.getItem("token")) {
    starCount.value = 0;
    return;
  }

  getStarCount()
    .then((count) => {
      starCount.value = count;
    })
    .catch((error) => {
      console.error("获取收藏数量失败:", error);
      starCount.value = 0;
    });
};

// 购物车变更后仅刷新购物车红点
const handleCartChanged = () => {
  if (!userInfo.token && !localStorage.getItem("token")) {
    cartCount.value = 0;
    return;
  }

  getCartCount()
    .then((count) => {
      cartCount.value = count;
    })
    .catch((error) => {
      console.error("获取购物车数量失败:", error);
      cartCount.value = 0;
    });
};

// 通知已读/新增后仅刷新通知红点
const handleNotificationChanged = () => {
  if (!userInfo.token && !localStorage.getItem("token")) {
    notifyCount.value = 0;
    return;
  }

  getUnreadCount()
    .then((res: { count: number }) => {
      notifyCount.value = res?.count ?? 0;
    })
    .catch(() => {
      notifyCount.value = 0;
    });
};

// 判断当前用户是否登录
const isLogin = () => {
  if (
    (!userInfo.id || userInfo.id === "") &&
    !userInfo.token &&
    !localStorage.getItem("token")
  ) {
    console.log("用户未登录");
    return false;
  }
  return true;
};

// 拦截未登录
const loginFilter = (path: string) => {
  // 如果有用户信息则转跳到对应的模块，负责转跳到登录页
  if (!isLogin()) {
    console.log("用户未登录");
    userStore.removeUserInfo();
    router.push(`/login`);
  } else {
    router.push(`/${path.toLowerCase()}`);
  }
};

// 处理菜单点击
const handleMenuClick = (menu: string) => {
  if (whitelist.value.includes(menu)) {
    router.push(`/${menu.toLowerCase()}`);
  } else {
    loginFilter(menu);
  }
};

// 处理退出登录
// const handleLogout = async () => {
//   console.log("退出登录");
//   // 调用退出登录API，清除用户信息
//   try {
//     const response = await request.post("/auth/logout") as unknown as any;
//     console.log("Logout response:", response);
//   } catch (error) {
//     console.error("退出登录失败:", error);
//   }
// };


// 转跳页面
const handleActionsClick = (action: string) => {
  loginFilter(action);
};

// 移动端菜单状态
const isMobileMenuOpen = ref(false);

// 方法
const toggleSearch = () => {
  isSearchActive.value = !isSearchActive.value;
  if (isSearchActive.value) {
    setTimeout(() => {
      searchInputRef.value?.focus();
    }, 100);
  }
};

const closeSearch = () => {
  isSearchActive.value = false;
};

const handleSearch = () => {
  const keyword = searchQuery.value.trim();
  if (!keyword) return;

  router.push({
    path: "/shop",
    query: { q: keyword },
  });

  isSearchActive.value = false;
};

const toggleMobileMenu = () => {
  isMobileMenuOpen.value = !isMobileMenuOpen.value;
};

// 组件挂载时获取数量
onMounted(() => {
  fetchCounts();
  window.addEventListener("favorite-changed", handleFavoriteChanged);
  window.addEventListener("cart-changed", handleCartChanged);
  window.addEventListener("notification-changed", handleNotificationChanged);
});

onUnmounted(() => {
  window.removeEventListener("favorite-changed", handleFavoriteChanged);
  window.removeEventListener("cart-changed", handleCartChanged);
  window.removeEventListener("notification-changed", handleNotificationChanged);
});

watch(
  () => route.fullPath,
  () => {
    fetchCounts();
  }
);

watch(
  () => userStore.userInfo.token,
  () => {
    fetchCounts();
  }
);
</script>

<style scoped lang="scss">
@use "@/styles/variables.scss" as *;

/* 导航栏容器 */
.nav-container {
  max-width: 1320px;
  margin: 0 auto;
  padding: 0 20px;
  width: 100%;
  box-sizing: border-box;
}

/* 导航栏样式 */
.header {
  background: white;
  border-bottom: 1px solid rgba(0, 0, 0, 0.05);
  position: sticky;
  top: 0;
  z-index: 1000;
  font-family: $font-family-base;

  .header-content {
    display: flex;
    align-items: center;
    justify-content: space-between;
    height: 70px;
    gap: 20px;
  }

  .logo {
    // 移除背景渐变，保持纯文字
    background: none !important;
    -webkit-background-clip: initial !important;
    -webkit-text-fill-color: initial !important;

    h1 {
      font-size: 22px;
      font-weight: 600;
      letter-spacing: 1px;
      color: $color-text;
      margin: 0;
    }
  }

  .main-nav {
    display: flex;
    flex: 1;
    min-width: 0;

    .nav-menu {
      border: none;
      border-bottom: none;
      flex: 1;
      display: flex;
      flex-wrap: wrap;
      justify-content: center;

      .el-menu-item {
        font-size: 14px;
        font-weight: 500;
        color: $color-text-secondary;
        letter-spacing: 0.5px;
        padding: 0 20px;
        transition: color 0.3s ease;

        &:hover,
        &.is-active {
          color: $color-primary;
        }
      }
    }
  }

  .mobile-menu-toggle {
    display: none;
    cursor: pointer;
    padding: 8px;
    border-radius: 8px;
    transition: all 0.3s ease;
    order: 1;
    background: transparent;
    border: 1px solid rgba(0, 0, 0, 0.1);

    &:hover {
      background-color: rgba(0, 0, 0, 0.02);
      border-color: rgba(0, 0, 0, 0.2);
      transform: translateY(-1px);
      box-shadow: 0 2px 4px rgba(0, 0, 0, 0.08);
    }
  }

  .mobile-menu {
    display: none;
    background: white;
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
    position: absolute;
    top: 100%;
    left: 0;
    right: 0;
    opacity: 0;
    visibility: hidden;
    transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
    transform: translateY(-10px) scale(0.98);
    border-radius: 0 0 12px 12px;
    overflow: hidden;

    &.is-open {
      display: block;
      opacity: 1;
      visibility: visible;
      transform: translateY(0) scale(1);
    }

    .mobile-nav-menu {
      border: none;
      padding: 16px 0;

      .el-menu-item {
        font-size: 15px;
        font-weight: 500;
        color: $color-text;
        padding: 14px 24px;
        margin: 0 8px;
        border-radius: 8px;
        transition: all 0.2s ease;

        &:hover,
        &.is-active {
          color: $color-primary;
          background-color: rgba($color-primary, 0.05);
        }
      }
    }
  }

  .header-actions {
    display: flex;
    align-items: center;
    gap: 20px;

    .search-wrapper {
      position: relative;

      .search-box {
        position: absolute;
        right: 100%;
        top: 50%;
        transform: translateY(-50%) translateX(100%);
        background: white;
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
        border-radius: 4px;
        padding: 4px;
        min-width: 200px;
        opacity: 0;
        visibility: hidden;
        transition: transform 0.3s ease, opacity 0.3s ease, visibility 0.3s ease;
      }

      &.is-active {
        .search-box {
          opacity: 1;
          visibility: visible;
          transform: translateY(-50%) translateX(0);
        }

        .search-toggle {
          background: $color-primary;
          color: white;

          &:hover {
            background: $color-primary;
          }
        }
      }

      .search-toggle {
        cursor: pointer;
        width: 36px;
        height: 36px;
        border-radius: 50%;
        transition: all 0.3s ease;
        display: flex;
        align-items: center;
        justify-content: center;
        flex-shrink: 0;

        &:hover {
          background-color: rgba($color-primary, 0.1);
          color: $color-primary;
        }
      }
    }

    .action-icon,
    .action-badge :deep(.el-icon) {
      cursor: pointer;
      padding: 4px;
      border-radius: 4px;
      transition: background-color 0.2s ease;
      font-size: 30px !important;

      &:hover {
        background-color: rgba(0, 0, 0, 0.05);
      }
    }

    .action-badge {
      display: inline-flex !important;
      align-items: center !important;
      justify-content: center !important;

      :deep(.el-badge__content) {
        margin-top: -4px !important;
        margin-left: 4px !important;
        padding: 0 6px !important;
        min-width: auto !important;
        line-height: 1 !important;
      }
    }
  }

  /* 响应式设计 */
  @media (max-width: 1024px) {
    .header-content {
      gap: 8px;
      flex-wrap: wrap;
      justify-content: center;
      align-items: center;
      height: 70px;
    }

    .main-nav {
      flex: 1 1 100%;
      order: 2;
      margin: 8px 0;

      .nav-menu {
        .el-menu-item {
          padding: 0 10px;
          font-size: 12px;
        }
      }
    }

    .logo {
      order: 0;
      flex: 1 1 100%;
      text-align: center;
      margin-bottom: 8px;

      h1 {
        font-size: 16px;
        white-space: nowrap;
      }
    }

    .header-actions {
      order: 1;
      gap: 10px;
      flex: 1 1 100%;
      justify-content: center;

      .action-badge :deep(.el-icon) {
        font-size: 20px !important;
      }

      .search-wrapper {
        .search-box {
          min-width: 120px;
          max-width: 180px;
        }
      }
    }

    @media (max-width: 768px) {
      .header-content {
        gap: 10px;
        flex-wrap: nowrap;
        justify-content: space-between;
        align-items: center;
        height: 70px;
      }

      .main-nav {
        display: none;
      }

      .mobile-menu-toggle {
        display: block;
        order: 2;
      }

      .logo {
        order: 0;
        flex: 1;
        text-align: left;
        margin-bottom: 0;

        h1 {
          font-size: 16px;
        }
      }

      .header-actions {
        order: 1;
        gap: 12px;
        flex: 0 0 auto;
        justify-content: flex-end;

        .search-wrapper {
          position: relative;

          .search-box {
            min-width: 160px;
            right: 0;
            top: 100%;
            transform: translateX(100%) translateY(0);
            margin-top: 48px;
            position: absolute;
            z-index: 1001;

            &.is-active {
              transform: translateX(0) translateY(0);
            }
          }
        }
      }
    }

    @media (max-width: 480px) {
      .header-content {
        padding: 12px 0;
        gap: 10px;
        flex-wrap: nowrap;
        justify-content: space-between;
        align-items: center;
        height: 70px;
      }

      .logo {
        flex: 1;
        min-width: 0;
        text-align: left;
        margin-bottom: 0;

        h1 {
          font-size: 18px;
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
        }
      }

      .header-actions {
        gap: 8px;
        flex: 0 0 auto;
        justify-content: flex-end;

        .action-badge :deep(.el-icon) {
          font-size: 20px !important;
        }

        .search-wrapper {
          .search-box {
            min-width: 140px;
          }
        }

        .mobile-menu-toggle {
          flex-shrink: 0;
        }
      }

      @media (max-width: 360px) {
        .header-content {
          gap: 8px;
          flex-wrap: nowrap;
          justify-content: space-between;
          align-items: center;
          height: 70px;
        }

        .logo {
          text-align: left;
          margin-bottom: 0;

          h1 {
            font-size: 16px;
          }
        }

        .header-actions {
          gap: 6px;
          flex: 0 0 auto;
          justify-content: flex-end;

          .action-badge :deep(.el-icon) {
            font-size: 20px !important;
          }

          .search-wrapper {
            .search-box {
              min-width: 120px;
            }
          }

          .mobile-menu-toggle {
            padding: 6px;
            flex-shrink: 0;

            .el-icon {
              font-size: 20px !important;
            }
          }
        }
      }
    }
  }
}
</style>
