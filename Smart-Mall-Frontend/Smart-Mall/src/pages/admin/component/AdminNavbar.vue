<template>
  <header class="admin-header">
    <!-- 顶部导航 -->
    <div class="admin-nav-container">
      <!-- Logo -->
      <div class="admin-logo">
        <el-icon :size="32" color="#ee9ca7"><OfficeBuilding /></el-icon>
        <!-- <el-icon :size="32" color="#1a1a1a"><OfficeBuilding /></el-icon> -->
        <span class="admin-logo-text">SmartMall Admin</span>
      </div>

      <!-- 管理员菜单 -->
      <nav class="admin-main-nav">
        <el-menu
          :default-active="activeMenu"
          mode="horizontal"
          :ellipsis="false"
          class="admin-nav-menu"
          @select="handleMenuSelect"
        >
          <el-menu-item index="dashboard">
            <el-icon><House /></el-icon>
            <span>仪表盘</span>
          </el-menu-item>
          <el-menu-item index="orders">
            <el-icon><List /></el-icon>
            <span>订单管理</span>
          </el-menu-item>
          <el-menu-item index="products">
            <el-icon><Box /></el-icon>
            <span>商品管理</span>
          </el-menu-item>
          <el-menu-item index="product-skus">
            <el-icon><Grid /></el-icon>
            <span>SKU 管理</span>
          </el-menu-item>
          <el-menu-item index="brands">
            <el-icon><Collection /></el-icon>
            <span>品牌管理</span>
          </el-menu-item>
          <el-menu-item index="activities">
            <el-icon><Present /></el-icon>
            <span>营销活动</span>
          </el-menu-item>
          <el-menu-item index="users">
            <el-icon><User /></el-icon>
            <span>用户管理</span>
          </el-menu-item>
          <el-menu-item index="categories">
            <el-icon><List /></el-icon>
            <span>分类管理</span>
          </el-menu-item>
        </el-menu>
      </nav>

      <!-- 右侧操作区 -->
      <div class="admin-header-actions">
        <!-- 通知 -->
        <!-- <el-badge :value="notificationCount" class="admin-action-badge" type="danger">
          <el-icon class="admin-action-icon" :size="20" @click="handleNotificationClick">
            <Bell />
          </el-icon>
        </el-badge> -->
        <el-badge class="admin-action-badge" type="danger">
          <el-icon class="admin-action-icon" :size="20" @click="handleNotificationClick">
            <Bell />
          </el-icon>
        </el-badge>

        <!-- 用户菜单 -->
        <div class="admin-user-menu">
          <div class="admin-user-info">
            <el-icon class="admin-user-avatar" :size="32"><UserFilled /></el-icon>
            <span class="admin-username">{{ adminName }}</span>
          </div>

          <!-- 下拉菜单 -->
          <el-dropdown trigger="click" @command="handleDropdownCommand">
            <el-icon class="admin-dropdown-icon" :size="16"><ArrowDown /></el-icon>
            <template #dropdown>
              <el-dropdown-menu class="admin-dropdown-menu">
                <!-- <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>
                  个人资料
                </el-dropdown-item> -->
                <!-- <el-dropdown-item command="settings">
                  <el-icon><Setting /></el-icon>
                  系统设置
                </el-dropdown-item> -->
                <el-dropdown-item command="logout" divided>
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </div>
  </header>
</template>

<script setup lang="ts">
import { ref, computed } from "vue";
import {
  OfficeBuilding,
  House,
  List,
  Box,
  User,
  DataAnalysis,
  Bell,
  UserFilled,
  ArrowDown,
  Setting,
  SwitchButton,
  Grid,
  Collection,
  Present,
} from "@element-plus/icons-vue";
import { useRouter, useRoute } from "vue-router";
import { useUserInfoStore } from "@/stores/user";
import adminUserService from "@/admin/service/AdminUserService";
import request from "@/admin/utils/request";
import { ElMessage } from "element-plus";

const router = useRouter();
const route = useRoute();

// 管理员信息
const adminName = ref("管理员");
const notificationCount = ref(3);

// 当前激活的菜单
const activeMenu = computed(() => {
  const path = route.path;
  if (path.includes("orders")) return "orders";
  if (path.includes("activities")) return "activities";
  if (path.includes("brands")) return "brands";
  if (path.includes("product-skus")) return "product-skus";
  if (path.includes("products")) return "products";
  if (path.includes("users")) return "users";
  if (path.includes("categories")) return "categories";
  return "dashboard";
});

// 处理菜单选择
const handleMenuSelect = (index: string) => {
  const routes: Record<string, string> = {
    dashboard: "/admin/dashboard",
    orders: "/admin/orders",
    products: "/admin/products",
    "product-skus": "/admin/product-skus",
    brands: "/admin/brands",
    activities: "/admin/activities",
    users: "/admin/users",
    categories: "/admin/categories",
  };

  if (routes[index]) {
    router.push(routes[index]);
  }
};

// 处理通知点击
const handleNotificationClick = () => {
  console.log("通知点击");
  // TODO: 跳转到通知页面或显示通知弹窗
};

// 处理下拉菜单命令
const handleDropdownCommand = (command: string) => {
  switch (command) {
    case "profile":
      // TODO: 跳转到个人资料页面
      console.log("跳转到个人资料");
      break;
    case "settings":
      router.push("/admin/settings");
      break;
    case "logout":
      handleLogout();
      break;
  }
};

// 退出登录
const handleLogout = async () => {
  console.log("退出登录");
  // 调用退出登录API，清除用户信息
  try {
    const response = await request.post("/auth/logout") as unknown as any;
    console.log("response:", response);
    

    // 清除用户信息和token
    adminUserService.clearAdminUserInfo();
    if (response && response === "成功退出登录") {
      ElMessage.success("退出登录成功");
      router.push('/admin/login');
    } else {
      ElMessage.error("退出登录失败");
    }

  } catch (error) {
    console.error("退出登录失败:", error);
  }
};
</script>

<style scoped lang="scss">
.admin-header {
  background: white;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 1000;
  width: 100%;
  padding: 0;
  margin: 0;
  overflow: visible;

  .admin-nav-container {
    width: 100%;
    max-width: 1400px;
    box-sizing: border-box;
    margin: 0 auto;
    padding: 0 30px;
    min-height: 70px;
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 24px;

    @media (max-width: 1200px) {
      padding: 0 20px;
      gap: 16px;
    }

    @media (max-width: 768px) {
      padding: 0 15px;
      gap: 12px;
    }
  }

  // Logo
  .admin-logo {
    display: flex;
    flex-shrink: 0;
    align-items: center;
    gap: 10px;
    cursor: pointer;
    transition: opacity 0.3s;

    &:hover {
      opacity: 0.8;
    }

    .admin-logo-text {
      font-size: 20px;
      font-weight: 600;
      color: #1a1a1a;
      letter-spacing: 0.5px;
      white-space: nowrap;
    }

    @media (max-width: 768px) {
      .admin-logo-text {
        display: none;
      }
    }
  }

  // 主导航菜单
  .admin-main-nav {
    flex: 1 1 auto;
    min-width: 0;
    overflow: visible;

    .admin-nav-menu {
      width: 100%;
      border: none;
      background: transparent;
      min-height: 70px;
      height: auto;
      display: flex;
      align-content: center;
      flex-wrap: wrap;
      row-gap: 0;

      :deep(.el-menu-item) {
        height: 42px !important;
        line-height: 42px !important;
        flex: 0 0 auto;
        min-width: auto;
        padding: 0 12px;
        font-size: 15px;
        font-weight: 500;
        color: #666;
        border-bottom: 3px solid transparent;
        transition: all 0.3s;

        &:hover {
          color: #ee9ca7;
          background-color: rgba(238, 156, 167, 0.05);
        }

        &.is-active {
          color: #ee9ca7;
          border-bottom-color: #ee9ca7;
          background-color: transparent;
        }

        .el-icon {
          margin-right: 6px;
          font-size: 18px;
        }
      }
    }

    @media (max-width: 1200px) {
      .admin-nav-menu {
        :deep(.el-menu-item) {
          padding: 0 8px;
          font-size: 14px;

          .el-icon {
            margin-right: 4px;
          }
        }
      }
    }
  }

  // 右侧操作区
  .admin-header-actions {
    display: flex;
    flex-shrink: 0;
    align-items: center;
    gap: 16px;

    @media (max-width: 768px) {
      gap: 10px;
    }

    .admin-action-badge {
      cursor: pointer;
      transition: transform 0.3s;

      &:hover {
        transform: scale(1.05);
      }

      .admin-action-icon {
        color: #666;
        transition: color 0.3s;

        &:hover {
          color: #ee9ca7;
        }
      }
    }

    // 用户菜单
    .admin-user-menu {
      position: relative;
      display: flex;
      align-items: center;
      gap: 10px;
      cursor: pointer;

      .admin-user-info {
        display: flex;
        align-items: center;
        gap: 10px;

        .admin-user-avatar {
          color: #ee9ca7;
          border: 2px solid rgba(238, 156, 167, 0.1);
          border-radius: 50%;
          padding: 4px;
        }

        .admin-username {
          font-size: 14px;
          font-weight: 500;
          color: #1a1a1a;
          white-space: nowrap;
        }
      }

      .admin-dropdown-icon {
        color: #666;
        transition: transform 0.3s;
      }

      &:hover .admin-dropdown-icon {
        color: #ee9ca7;
        transform: rotate(180deg);
      }
    }
  }
}

// 下拉菜单样式
.admin-dropdown-menu {
  :deep(.el-dropdown-menu__item) {
    display: flex;
    align-items: center;
    gap: 10px;
    font-size: 14px;

    .el-icon {
      font-size: 16px;
    }

    &:hover {
      background-color: rgba(238, 156, 167, 0.1);
    }
  }
}
</style>
