<template>
  <div class="dashboard-sidebar">
    <div class="sidebar-menu">
      <div 
        v-for="item in menuItems" 
        :key="item.id"
        class="menu-item"
        :class="{ active: activeMenu === item.id }"
        @click="handleMenuClick(item.id)"
      >
        <el-icon class="menu-icon">
          <component :is="item.icon" />
        </el-icon>
        <span class="menu-text">{{ item.label }}</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import { 
  House, 
  Goods, 
  Tickets, 
  User, 
  DataAnalysis, 
  Setting 
} from '@element-plus/icons-vue';

// Props
const props = defineProps<{
  activeMenu: string;
}>();

// Emits
const emit = defineEmits<{
  (e: 'menu-click', menuId: string): void;
}>();

// Menu items
const menuItems = [
  { id: 'dashboard', label: 'Dashboard', icon: House },
  { id: 'products', label: 'Products', icon: Goods },
  { id: 'orders', label: 'Orders', icon: Tickets },
  { id: 'customers', label: 'Customers', icon: User },
  { id: 'analytics', label: 'Analytics', icon: DataAnalysis }
  // { id: 'settings', label: 'Settings', icon: Setting } // 暂时隐藏，后续再补充实现
];

// Handle menu click
const handleMenuClick = (menuId: string) => {
  emit('menu-click', menuId);
};
</script>

<style scoped lang="scss">
.dashboard-sidebar {
  width: 240px;
  background: white;
  box-shadow: 2px 0 12px 0 rgba(0, 0, 0, 0.05);
  padding: 24px 0;
  position: sticky;
  top: 64px;
  height: calc(100vh - 64px);

  .sidebar-menu {
    .menu-item {
      padding: 12px 24px;
      display: flex;
      align-items: center;
      gap: 12px;
      font-size: 14px;
      color: #606266;
      cursor: pointer;
      transition: all 0.3s ease;

      &:hover {
        background: rgba(238, 156, 167, 0.1);
        color: #ee9ca7;
      }

      &.active {
        background: rgba(238, 156, 167, 0.1);
        color: #ee9ca7;
        font-weight: 500;
        border-right: 3px solid #ee9ca7;
      }

      .menu-icon {
        font-size: 18px;
      }
    }
  }

  // Responsive Design
  @media (max-width: 768px) {
    width: 200px;

    .sidebar-menu {
      .menu-item {
        padding: 10px 16px;
        font-size: 13px;

        .menu-icon {
          font-size: 16px;
        }
      }
    }
  }

  @media (max-width: 576px) {
    width: 180px;

    .sidebar-menu {
      .menu-item {
        padding: 8px 12px;

        .menu-text {
          font-size: 12px;
        }
      }
    }
  }

  @media (max-width: 480px) {
    width: 100%;
    height: auto;
    position: static;
    box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
    padding: 16px 0;

    .sidebar-menu {
      display: flex;
      overflow-x: auto;
      gap: 8px;
      padding: 0 16px;

      .menu-item {
        white-space: nowrap;
        border-right: none;
        border-bottom: 3px solid transparent;

        &.active {
          border-right: none;
          border-bottom: 3px solid #ee9ca7;
        }
      }
    }
  }
}
</style>
