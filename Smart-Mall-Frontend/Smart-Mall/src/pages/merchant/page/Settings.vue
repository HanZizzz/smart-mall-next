<template>
  <div class="merchant-settings">
    <!-- Header -->
    <div class="dashboard-header">
      <div class="header-left">
        <div class="logo">Merchant Dashboard</div>
        <div class="breadcrumb">Home / Settings</div>
      </div>
      <div class="header-right">
        <div class="user-info">
          <div class="user-avatar">M</div>
          <div class="user-name">Merchant</div>
        </div>
      </div>
    </div>

    <!-- Main Content Area -->
    <div class="dashboard-content">
      <!-- Sidebar Component -->
      <Sidebar :active-menu="activeMenu" @menu-click="setActiveMenu" />

      <!-- Main Content -->
      <div class="dashboard-main">
        <!-- Section Title -->
        <h1 class="section-title">Settings</h1>

        <!-- Settings Cards -->
        <div class="settings-container">
          <!-- Profile Settings -->
          <div class="settings-card">
            <div class="card-header">
              <h3 class="card-title">Profile Settings</h3>
            </div>
            <el-form :model="profileForm" label-width="120px">
              <el-form-item label="Store Name">
                <el-input v-model="profileForm.storeName" placeholder="Enter store name" />
              </el-form-item>
              <el-form-item label="Email">
                <el-input v-model="profileForm.email" placeholder="Enter email" />
              </el-form-item>
              <el-form-item label="Phone">
                <el-input v-model="profileForm.phone" placeholder="Enter phone number" />
              </el-form-item>
              <el-form-item label="Address">
                <el-input v-model="profileForm.address" type="textarea" :rows="2" placeholder="Enter address" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary">Save Changes</el-button>
                <el-button>Cancel</el-button>
              </el-form-item>
            </el-form>
          </div>

          <!-- Notification Settings -->
          <div class="settings-card">
            <div class="card-header">
              <h3 class="card-title">Notification Settings</h3>
            </div>
            <div class="notification-list">
              <div class="notification-item">
                <div class="notification-info">
                  <div class="notification-title">Order Notifications</div>
                  <div class="notification-desc">Receive emails when new orders are placed</div>
                </div>
                <el-switch v-model="notifications.order" />
              </div>
              <div class="notification-item">
                <div class="notification-info">
                  <div class="notification-title">Inventory Alerts</div>
                  <div class="notification-desc">Get notified when products are low in stock</div>
                </div>
                <el-switch v-model="notifications.inventory" />
              </div>
              <div class="notification-item">
                <div class="notification-info">
                  <div class="notification-title">Weekly Reports</div>
                  <div class="notification-desc">Receive weekly sales reports via email</div>
                </div>
                <el-switch v-model="notifications.reports" />
              </div>
            </div>
          </div>

          <!-- Security Settings -->
          <div class="settings-card">
            <div class="card-header">
              <h3 class="card-title">Security Settings</h3>
            </div>
            <el-form :model="securityForm" label-width="120px">
              <el-form-item label="Current Password">
                <el-input v-model="securityForm.currentPassword" type="password" placeholder="Enter current password" />
              </el-form-item>
              <el-form-item label="New Password">
                <el-input v-model="securityForm.newPassword" type="password" placeholder="Enter new password" />
              </el-form-item>
              <el-form-item label="Confirm Password">
                <el-input v-model="securityForm.confirmPassword" type="password" placeholder="Confirm new password" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary">Update Password</el-button>
              </el-form-item>
            </el-form>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import Sidebar from '../component/Sidebar.vue';

const router = useRouter();

// Active menu state
const activeMenu = ref('settings');

// Set active menu and navigate
const setActiveMenu = (menu: string) => {
  activeMenu.value = menu;
  const routes: Record<string, string> = {
    dashboard: '/merchant/dashboard',
    products: '/merchant/products',
    orders: '/merchant/orders',
    customers: '/merchant/customers',
    analytics: '/merchant/analytics',
    settings: '/merchant/settings'
  };
  if (routes[menu]) {
    router.push(routes[menu]);
  }
};

// Profile form data
const profileForm = ref({
  storeName: 'Your Store Name',
  email: 'merchant@example.com',
  phone: '+1 234 567 8900',
  address: '123 Business Street, City, Country'
});

// Notification settings
const notifications = ref({
  order: true,
  inventory: true,
  reports: false
});

// Security form data
const securityForm = ref({
  currentPassword: '',
  newPassword: '',
  confirmPassword: ''
});
</script>

<style scoped lang="scss">
@import '../styles/Settings.scss';
</style>
