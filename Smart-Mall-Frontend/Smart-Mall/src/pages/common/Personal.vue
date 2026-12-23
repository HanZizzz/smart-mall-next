<template>
  <div class="personal-page">
    <!-- 顶部欢迎条 -->
    <TopBar />

    <!-- 导航栏组件 -->
    <NavBar />

    <!-- 个人信息部分 -->
    <section class="profile-section">
      <div class="container">
        <el-row :gutter="40">
          <el-col :span="8">
            <div class="profile-image">
              <div class="avatar-wrapper">
                <el-image
                  :src="VITE_IMG_BASE_URL + userInfo.avatar"
                  fit="cover"
                  class="avatar"
                />
              </div>
              <div class="status-indicator"></div>
            </div>
          </el-col>
          <el-col :span="16">
            <div class="profile-content">
              <div class="profile-header">
                <span class="section-subtitle">Welcome Back</span>
                <!-- <h2 class="section-title">{{ userInfo.username }}</h2> -->
                <h2 class="section-title">{{ userInfo.nickname }}</h2>
                <p class="profile-text">
                  Manage your profile, orders, and preferences all in one place.
                </p>
              </div>

              <div class="profile-stats">
                <el-row :gutter="30">
                  <el-col :span="8">
                    <div class="stat-item">
                      <h3 class="stat-number">{{ userStats.orders }}</h3>
                      <p class="stat-label">Orders</p>
                    </div>
                  </el-col>
                  <el-col :span="8">
                    <div class="stat-item">
                      <h3 class="stat-number">{{ userStats.wishlist }}</h3>
                      <p class="stat-label">Wishlist</p>
                    </div>
                  </el-col>
                  <el-col :span="8">
                    <div class="stat-item">
                      <h3 class="stat-number">{{ userStats.reviews }}</h3>
                      <p class="stat-label">Reviews</p>
                    </div>
                  </el-col>
                </el-row>
              </div>

              <!-- 个人详细信息 -->
              <div class="profile-details">
                <div class="details-header">
                  <h3>Personal Details</h3>
                  <el-button type="primary" size="small" @click="openProfileEditDialog">Edit Details</el-button>
                </div>
                <el-row :gutter="20">
                  <el-col :span="12">
                    <div class="detail-item">
                      <span class="detail-label">User ID:</span>
                      <span class="detail-value">{{ userInfo.id }}</span>
                    </div>
                    <div class="detail-item">
                      <span class="detail-label">Email:</span>
                      <span class="detail-value">{{ userInfo.email }}</span>
                    </div>
                    <div class="detail-item">
                      <span class="detail-label">Phone:</span>
                      <span class="detail-value">{{ userInfo.phone }}</span>
                    </div>
                    <div class="detail-item">
                      <span class="detail-label">Username:</span>
                      <!-- <span class="detail-value">{{ userInfo.nickname }}</span> -->
                      <span class="detail-value">{{ userInfo.username }}</span>
                    </div>
                  </el-col>
                  <el-col :span="12">
                    <div class="detail-item">
                      <span class="detail-label">Gender:</span>
                      <span class="detail-value">{{
                        userInfo.gender === 1 ? "Male" : "Female"
                      }}</span>
                    </div>
                    <div class="detail-item">
                      <span class="detail-label">Birth Date:</span>
                      <span class="detail-value">{{ userInfo.birthday }}</span>
                    </div>
                    <div class="detail-item">
                      <span class="detail-label">Created At:</span>
                      <span class="detail-value">{{ userInfo.createTime }}</span>
                    </div>
                  </el-col>
                </el-row>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>
    </section>

    <!-- 功能卡片部分 -->
    <section class="features-section">
      <div class="container">
        <div class="section-header center">
          <span class="section-subtitle">My Account</span>
          <h2 class="section-title">Manage Your Profile</h2>
        </div>
        <el-row :gutter="30">
          <el-col :span="6" :xs="24" :sm="12" :md="6">
            <div class="feature-card">
              <div class="feature-icon">
                <el-icon :size="48" color="#ee9ca7"><User /></el-icon>
              </div>
              <h3 class="feature-title">Personal Info</h3>
              <p class="feature-description">
                Update your personal details and contact information.
              </p>
              <el-button type="primary" class="feature-btn" @click="openProfileEditDialog">Edit Profile</el-button>
            </div>
          </el-col>
          <el-col :span="6" :xs="24" :sm="12" :md="6">
            <div class="feature-card">
              <div class="feature-icon">
                <el-icon :size="48" color="#ee9ca7"><ShoppingBag /></el-icon>
              </div>
              <h3 class="feature-title">My Orders</h3>
              <p class="feature-description">Track your orders and view order history.</p>
              <el-button type="primary" class="feature-btn" @click="openOrderInfo"
                >View Orders</el-button
              >
            </div>
          </el-col>
          <el-col :span="6" :xs="24" :sm="12" :md="6">
            <div class="feature-card">
              <div class="feature-icon">
                <el-icon :size="48" color="#ee9ca7"><Star /></el-icon>
              </div>
              <h3 class="feature-title">Wishlist</h3>
              <p class="feature-description">Manage your saved items and favorites.</p>
              <el-button type="primary" class="feature-btn" @click="openWishlist"
                >View Wishlist</el-button
              >
            </div>
          </el-col>
          <el-col :span="6" :xs="24" :sm="12" :md="6">
            <div class="feature-card">
              <div class="feature-icon">
                <el-icon :size="48" color="#ee9ca7"><Location /></el-icon>
              </div>
              <h3 class="feature-title">Address</h3>
              <p class="feature-description">Manage your delivery addresses.</p>
              <el-button
                type="primary"
                class="feature-btn"
                @click="showAddressDialog = true"
                >Manage Address</el-button
              >
            </div>
          </el-col>
        </el-row>
      </div>
    </section>

    <!-- 历史记录部分 -->
    <section class="history-section">
      <div class="container">
        <div class="section-header">
          <span class="section-subtitle">Activity</span>
          <h2 class="section-title">My History</h2>
        </div>
        <el-row :gutter="30">
          <!-- 浏览历史 -->
          <el-col :span="12" :xs="24" :sm="24" :md="12">
            <div class="history-card">
              <h3 class="history-title">
                <el-icon :size="24" color="#ee9ca7"><View /></el-icon>
                Browsing History
              </h3>
              <div class="history-list" v-if="displayedBrowsingHistory.length > 0">
                <div
                  v-for="(item, index) in displayedBrowsingHistory"
                  :key="item.productId || index"
                  class="history-item"
                  @click="openProductDetail(item.productId)"
                >
                  <el-image :src="item.image" fit="cover" class="history-image" />
                  <div class="history-info">
                    <h4 class="history-item-title">{{ item.title }}</h4>
                    <p class="history-item-time">{{ item.time }}</p>
                  </div>
                </div>
              </div>
              <el-empty v-else description="暂无浏览历史" />
              <el-button
                v-if="browsingHistory.length > 0"
                type="text"
                class="history-more"
                @click="toggleBrowsingHistory"
                >{{ browsingHistoryExpanded ? "Collapse" : "View All" }}</el-button
              >
            </div>
          </el-col>
          <!-- 支付记录 -->
          <el-col :span="12" :xs="24" :sm="24" :md="12">
            <div class="history-card">
              <h3 class="history-title">
                <el-icon :size="24" color="#ee9ca7"><Money /></el-icon>
                Payment History
              </h3>
              <div class="history-list">
                <div
                  v-for="(item, index) in paymentHistory"
                  :key="index"
                  class="history-item"
                >
                  <div class="payment-status" :class="item.status">
                    {{ item.status }}
                  </div>
                  <div class="history-info">
                    <h4 class="history-item-title">Order #{{ item.orderId }}</h4>
                    <p class="history-item-amount">${{ item.amount }}</p>
                    <p class="history-item-time">{{ item.time }}</p>
                  </div>
                </div>
              </div>
              <el-button type="text" class="history-more" @click="openOrderInfo"
                >View All</el-button
              >
            </div>
          </el-col>
        </el-row>
      </div>
    </section>

    <!-- 编辑个人资料弹窗 -->
    <el-dialog v-model="profileEditDialogVisible" title="Edit Profile" width="520px" class="profile-edit-dialog">
      <el-form :model="profileEditForm" label-width="110px">
        <el-form-item label="Nickname">
          <el-input v-model="profileEditForm.nickname" placeholder="Nickname" />
        </el-form-item>
        <el-form-item label="Email">
          <el-input v-model="profileEditForm.email" placeholder="Email" />
        </el-form-item>
        <el-form-item label="Phone">
          <el-input v-model="profileEditForm.phone" placeholder="Phone number" />
        </el-form-item>
        <el-form-item label="Gender">
          <el-select v-model="profileEditForm.gender" placeholder="Select gender" style="width: 100%">
            <el-option :value="1" label="Male" />
            <el-option :value="0" label="Female" />
          </el-select>
        </el-form-item>
        <el-form-item label="Birthday">
          <el-date-picker
            v-model="profileEditForm.birthday"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="Select birthday"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="Avatar">
          <div class="avatar-upload-panel">
            <div class="avatar-preview" @click="triggerProfileAvatarInput">
              <el-image
                v-if="profileAvatarPreview || getAvatarUrl(userInfo.avatar)"
                :src="profileAvatarPreview || getAvatarUrl(userInfo.avatar)"
                fit="cover"
                class="avatar-preview-image"
              />
              <div v-else class="avatar-placeholder">No Avatar</div>
              <div class="avatar-mask">Click To Change</div>
            </div>
            <div class="avatar-upload-actions">
              <el-button type="primary" plain @click="triggerProfileAvatarInput">Choose Image</el-button>
              <el-button
                v-if="profileAvatarFile || profileAvatarPreview"
                type="danger"
                plain
                @click="clearProfileAvatar"
              >
                Remove
              </el-button>
            </div>
            <p class="avatar-upload-hint">支持 jpg/png/webp，未选择则保持原头像。</p>
            <input
              ref="profileAvatarInputRef"
              class="hidden-file-input"
              type="file"
              accept="image/*"
              @change="handleProfileAvatarChange"
            />
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="profileEditDialogVisible = false">Cancel</el-button>
        <el-button type="primary" :loading="profileSaving" @click="saveProfileEdit">Save</el-button>
      </template>
    </el-dialog>

    <!-- 地址管理弹窗 -->
    <el-dialog
      v-model="showAddressDialog"
      title="Manage Addresses"
      width="80%"
      :before-close="handleClose"
    >
      <div class="address-dialog-content">
        <el-row :gutter="30">
          <el-col
            :span="8"
            :xs="24"
            :sm="12"
            :md="8"
            v-for="(address, index) in addresses"
            :key="index"
          >
            <div class="address-card">
              <div class="address-header">
                <h4 class="address-name">{{ address.name }}</h4>
                <div class="address-actions">
                  <el-button
                    size="small"
                    type="text"
                    class="address-edit"
                    @click="handleEdit(address)"
                    >Edit</el-button
                  >
                  <el-button
                    size="small"
                    type="text"
                    class="address-delete"
                    style="color: #ef4444"
                    @click="handleDelete(address.id)"
                    >Delete</el-button
                  >
                </div>
              </div>
              <p class="address-details">{{ address.street }}</p>
              <p class="address-details">
                {{ address.city }}, {{ address.state }} {{ address.zip }}
              </p>
              <p class="address-phone">{{ address.phone }}</p>
              <div class="address-actions">
                <el-checkbox v-model="address.default" label="Default"></el-checkbox>
              </div>
            </div>
          </el-col>
          <el-col :span="8" :xs="24" :sm="12" :md="8">
            <div class="address-card add-address" @click="openAddDialog">
              <div class="add-icon">
                <el-icon :size="48" color="#ee9ca7"><Plus /></el-icon>
              </div>
              <h4 class="add-title">Add New Address</h4>
              <p class="add-description">Add a new delivery address</p>
            </div>
          </el-col>
        </el-row>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showAddressDialog = false">Cancel</el-button>
          <el-button type="primary" @click="saveAddresses">Save Changes</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 编辑地址弹窗 -->
    <el-dialog v-model="editDialogVisible" title="Edit Address" width="500px">
      <el-form :model="editAddressForm" label-width="100px">
        <el-form-item label="Recipient">
          <el-input
            v-model="editAddressForm.recipient"
            placeholder="Recipient name"
          ></el-input>
        </el-form-item>
        <el-form-item label="Phone">
          <el-input v-model="editAddressForm.phone" placeholder="Phone number"></el-input>
        </el-form-item>
        <el-form-item label="Province">
          <el-input v-model="editAddressForm.province" placeholder="Province"></el-input>
        </el-form-item>
        <el-form-item label="City">
          <el-input v-model="editAddressForm.city" placeholder="City"></el-input>
        </el-form-item>
        <el-form-item label="District">
          <el-input v-model="editAddressForm.district" placeholder="District"></el-input>
        </el-form-item>
        <el-form-item label="Detail Address">
          <el-input
            v-model="editAddressForm.detailAddress"
            placeholder="Detail address"
          ></el-input>
        </el-form-item>
        <el-form-item label="Default">
          <el-checkbox v-model="editAddressForm.asDefault" true-label="1" false-label="0"
            >Set as default</el-checkbox
          >
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">Cancel</el-button>
        <el-button type="primary" @click="saveEditAddress">Save</el-button>
      </template>
    </el-dialog>

    <!-- 添加地址弹窗 -->
    <el-dialog v-model="addDialogVisible" title="Add New Address" width="500px">
      <el-form :model="addAddressForm" label-width="100px">
        <el-form-item label="Recipient">
          <el-input
            v-model="addAddressForm.recipient"
            placeholder="Recipient name"
          ></el-input>
        </el-form-item>
        <el-form-item label="Phone">
          <el-input v-model="addAddressForm.phone" placeholder="Phone number"></el-input>
        </el-form-item>
        <el-form-item label="Province">
          <el-input v-model="addAddressForm.province" placeholder="Province"></el-input>
        </el-form-item>
        <el-form-item label="City">
          <el-input v-model="addAddressForm.city" placeholder="City"></el-input>
        </el-form-item>
        <el-form-item label="District">
          <el-input v-model="addAddressForm.district" placeholder="District"></el-input>
        </el-form-item>
        <el-form-item label="Detail Address">
          <el-input
            v-model="addAddressForm.detailAddress"
            placeholder="Detail address"
          ></el-input>
        </el-form-item>
        <el-form-item label="Default">
          <el-checkbox v-model="addAddressForm.asDefault" true-label="1" false-label="0"
            >Set as default</el-checkbox
          >
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addDialogVisible = false">Cancel</el-button>
        <el-button type="primary" @click="addAddress">Save</el-button>
      </template>
    </el-dialog>

    <!-- 底部区域 -->
    <Footer />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from "vue";
import {
  User,
  ShoppingBag,
  Star,
  Plus,
  Location,
  View,
  Money,
} from "@element-plus/icons-vue";
import NavBar from "@/components/NavBar.vue";
import Footer from "@/components/Footer.vue";
import TopBar from "@/components/TopBar.vue";
import { useUserInfoStore } from "@/stores/user";
import { storeToRefs } from "pinia";
import request from "@/utils/request";
import { ElMessage } from "element-plus";
import { useRouter } from "vue-router";
import { getCurrentUserInfo, getStarCount, getBrowsingHistory, modifyCurrentUserInfo } from "@/api/user";

// 使用 Pinia store 中的用户信息
const userStore = useUserInfoStore();
const { userInfo } = storeToRefs(userStore);

const router = useRouter();

// 获取环境变量
const VITE_IMG_BASE_URL = import.meta.env.VITE_IMG_BASE_URL;

interface OrderRecord {
  orderNo: string;
  actualAmount: number;
  paymentStatus: number;
  paidTime: string | null;
  createTime: string;
}

interface BrowsingHistoryRecord {
  productId: number;
  productName: string;
  productImage: string;
  lastBrowseTime: string;
}

// 用户统计数据
const userStats = ref({
  orders: 0,
  wishlist: 0,
  reviews: 0,
});

const profileEditDialogVisible = ref(false);
const profileSaving = ref(false);
const profileEditForm = ref({
  nickname: "",
  email: "",
  phone: "",
  gender: 0,
  birthday: "",
});
const profileAvatarFile = ref<File | null>(null);
const profileAvatarPreview = ref("");
const profileAvatarInputRef = ref<HTMLInputElement | null>(null);

// 地址数据
interface Address {
  id: number;
  name: string;
  street: string;
  city: string;
  state: string;
  zip: string;
  phone: string;
  default: boolean;
  // 新增字段用于编辑
  recipient?: string;
  detailAddress?: string;
  province?: string;
  district?: string;
  asDefault?: number;
}

const addresses = ref<Address[]>([]);

// 编辑弹窗相关
const editDialogVisible = ref(false);
const currentAddress = ref<Address | null>(null);
const editAddressForm = ref({
  recipient: "",
  phone: "",
  province: "",
  city: "",
  district: "",
  detailAddress: "",
  asDefault: 0,
});

// 打开编辑弹窗
const handleEdit = (address: Address) => {
  currentAddress.value = address;
  editAddressForm.value = {
    recipient: address.name,
    phone: address.phone,
    province: address.state,
    city: address.city,
    district: address.zip,
    detailAddress: address.street,
    asDefault: address.default ? 1 : 0,
  };
  editDialogVisible.value = true;
};

// 保存修改后的地址
const saveEditAddress = () => {
  if (!currentAddress.value) return;

  request({
    url: `/user/address/${currentAddress.value.id}`,
    method: "put",
    data: {
      recipient: editAddressForm.value.recipient,
      phone: editAddressForm.value.phone,
      province: editAddressForm.value.province,
      city: editAddressForm.value.city,
      district: editAddressForm.value.district,
      detailAddress: editAddressForm.value.detailAddress,
      asDefault: editAddressForm.value.asDefault,
    },
  })
    .then((response: any) => {
      console.log("修改地址成功:", response);
      if (
        response &&
        (response.statusCode === "OK" || response.statusCodeValue === 200)
      ) {
        ElMessage.success("地址修改成功");
        editDialogVisible.value = false;
        // 重新获取地址列表以实时更新
        getAddressList();
      } else {
        ElMessage.error("修改地址失败");
      }
    })
    .catch((error: any) => {
      console.error("修改地址失败:", error);
      ElMessage.error("修改地址失败");
    });
};

// 删除地址
const handleDelete = (addressId: number) => {
  request({
    url: `/user/address/${addressId}`,
    method: "delete",
  })
    .then((response: any) => {
      console.log("删除地址成功:", response);
      if (
        response &&
        (response.statusCode === "OK" || response.statusCodeValue === 200)
      ) {
        ElMessage.success("地址删除成功");
        // 重新获取地址列表以实时更新
        getAddressList();
      } else {
        ElMessage.error("删除地址失败");
      }
    })
    .catch((error: any) => {
      console.error("删除地址失败:", error);
      ElMessage.error("删除地址失败");
    });
};

// 获取地址列表
const getAddressList = () => {
  request({
    url: "/user/address/list",
    method: "get",
  })
    .then((response: any) => {
      console.log("获取地址列表成功:", response);
      if (
        response &&
        (response.statusCode === "OK" || response.statusCodeValue === 200)
      ) {
        // 将后端数据转换为前端需要的格式
        addresses.value = response.body.map((addr: any) => ({
          id: addr.id,
          name: addr.recipient,
          street: addr.detailAddress,
          city: addr.city,
          state: addr.province,
          zip: addr.district,
          phone: addr.phone,
          default: addr.asDefault === 1,
        }));
      } else {
        ElMessage.error("获取地址列表失败");
      }
    })
    .catch((error: any) => {
      console.error("获取地址列表失败:", error);
      ElMessage.error("获取地址列表失败");
    });
};

// 浏览历史
const browsingHistory = ref<Array<{ productId: number; title: string; image: string; time: string }>>([]);
const browsingHistoryExpanded = ref(false);
const displayedBrowsingHistory = computed(() => {
  return browsingHistoryExpanded.value ? browsingHistory.value : browsingHistory.value.slice(0, 3);
});

const toggleBrowsingHistory = () => {
  browsingHistoryExpanded.value = !browsingHistoryExpanded.value;
};

const openProfileEditDialog = () => {
  profileEditForm.value = {
    nickname: userInfo.value.nickname || "",
    email: userInfo.value.email || "",
    phone: userInfo.value.phone || "",
    gender: Number(userInfo.value.gender ?? 0),
    birthday: userInfo.value.birthday || "",
  };
  clearProfileAvatar();
  profileEditDialogVisible.value = true;
};

const getAvatarUrl = (avatar?: string) => {
  if (!avatar) return "";
  if (avatar.startsWith("http") || avatar.startsWith("blob:")) return avatar;
  return `${VITE_IMG_BASE_URL || ""}${avatar}`;
};

const openProductDetail = (productId: number) => {
  if (!productId) return;
  const url = router.resolve({ path: `/product/${productId}` }).href;
  window.open(url, "_blank");
};

const triggerProfileAvatarInput = () => {
  profileAvatarInputRef.value?.click();
};

const clearProfileAvatar = () => {
  profileAvatarFile.value = null;
  if (profileAvatarPreview.value) {
    URL.revokeObjectURL(profileAvatarPreview.value);
    profileAvatarPreview.value = "";
  }
  if (profileAvatarInputRef.value) {
    profileAvatarInputRef.value.value = "";
  }
};

const handleProfileAvatarChange = (event: Event) => {
  const input = event.target as HTMLInputElement;
  const file = input.files?.[0] || null;
  if (!file) {
    clearProfileAvatar();
    return;
  }

  if (!file.type.startsWith("image/")) {
    ElMessage.warning("请选择图片文件");
    clearProfileAvatar();
    return;
  }

  if (profileAvatarPreview.value) {
    URL.revokeObjectURL(profileAvatarPreview.value);
  }

  profileAvatarFile.value = file;
  profileAvatarPreview.value = URL.createObjectURL(file);
};

const saveProfileEdit = async () => {
  profileSaving.value = true;
  try {
    const formData = new FormData();

    const nickname = profileEditForm.value.nickname?.trim();
    const email = profileEditForm.value.email?.trim();
    const phone = profileEditForm.value.phone?.trim();
    const birthday = profileEditForm.value.birthday?.trim();
    const gender = Number(profileEditForm.value.gender ?? 0);

    if (nickname && nickname !== (userInfo.value.nickname || "")) {
      formData.append("nickname", nickname);
    }
    if (email && email !== (userInfo.value.email || "")) {
      formData.append("email", email);
    }
    if (phone && phone !== (userInfo.value.phone || "")) {
      formData.append("phone", phone);
    }
    if (Number.isFinite(gender) && gender !== Number(userInfo.value.gender ?? 0)) {
      formData.append("gender", String(gender));
    }
    if (birthday && birthday !== (userInfo.value.birthday || "")) {
      formData.append("birthday", birthday);
    }
    if (profileAvatarFile.value) {
      formData.append("avatar", profileAvatarFile.value);
    }

    if (Array.from(formData.keys()).length === 0) {
      ElMessage.info("未检测到需要修改的字段");
      profileSaving.value = false;
      return;
    }

    const response: any = await modifyCurrentUserInfo(formData);
    if (response && (response.statusCode === "OK" || response.statusCodeValue === 200)) {
      ElMessage.success("个人信息更新成功");
      profileEditDialogVisible.value = false;
      clearProfileAvatar();
      await loadCurrentUserInfo();
      await loadStatsAndPaymentHistory();
    } else {
      ElMessage.error("个人信息更新失败");
    }
  } catch (error) {
    console.error("个人信息更新失败:", error);
    ElMessage.error("个人信息更新失败");
  } finally {
    profileSaving.value = false;
  }
};

// 订单记录
const openOrderInfo = () => {
  if (router) {
    const url = router.resolve({ path: "/orders" }).href;
    window.open(url, "_blank");
  }
};

const openWishlist = () => {
  router.push("/star");
};

// 支付记录
const paymentHistory = ref<any[]>([]);

const formatDateTime = (dateStr?: string | null) => {
  if (!dateStr) return "-";
  return new Date(dateStr).toLocaleString("zh-CN", {
    year: "numeric",
    month: "2-digit",
    day: "2-digit",
    hour: "2-digit",
    minute: "2-digit",
  });
};

const getPaymentStatusText = (paymentStatus: number) => {
  if (paymentStatus === 1) return "Completed";
  if (paymentStatus === 0) return "Pending";
  return "Failed";
};

const loadCurrentUserInfo = async () => {
  try {
    const response: any = await getCurrentUserInfo();
    const data = response?.body || response;

    if (!data) return;

    userStore.changeInfoToStore({
      id: data.id?.toString() || "",
      token: userStore.userInfo.token || localStorage.getItem("token") || "",
      username: data.username || "",
      email: data.email || "",
      phone: data.phone || "",
      nickname: data.nickname || "",
      avatar: data.avatar || "",
      gender: data.gender ?? 0,
      birthday: data.birthday || "",
      status: data.status ?? 0,
      createTime: data.createTime || "",
      lastLoginTime: data.lastLoginTime || "",
      roleCodes: Array.isArray(data.roleCodes) ? data.roleCodes : [],
    });
  } catch (error) {
    console.error("获取用户信息失败:", error);
  }
};

const loadStatsAndPaymentHistory = async () => {
  try {
    const [orderResponse, wishlistCount] = (await Promise.all([
      request({
        url: "/order/list",
        method: "get",
        params: {
          page: 1,
          size: 10,
        },
      }),
      getStarCount(),
    ])) as [any, number];

    const records: OrderRecord[] = Array.isArray(orderResponse?.body?.records)
      ? orderResponse.body.records
      : [];

    userStats.value.orders = Number(orderResponse?.body?.total ?? records.length ?? 0);
    userStats.value.wishlist = Number(wishlistCount ?? 0);

    paymentHistory.value = records.slice(0, 3).map((record: OrderRecord, index: number) => ({
      id: index + 1,
      orderId: record.orderNo,
      amount: Number(record.actualAmount || 0).toFixed(2),
      time: formatDateTime(record.paidTime || record.createTime),
      status: getPaymentStatusText(Number(record.paymentStatus ?? 0)),
    }));
  } catch (error) {
    console.error("获取个人中心统计失败:", error);
  }
};

const loadBrowsingHistory = async () => {
  try {
    const response: any = await getBrowsingHistory({ pageNum: 1, pageSize: 10 });

    if (response && (response.statusCode === "OK" || response.statusCodeValue === 200)) {
      const list: BrowsingHistoryRecord[] = Array.isArray(response?.body?.list)
        ? response.body.list
        : [];

      browsingHistory.value = list.map((item) => ({
        productId: Number(item.productId || 0),
        title: item.productName || "",
        image: getAvatarUrl(item.productImage || ""),
        time: formatDateTime(item.lastBrowseTime || ""),
      }));
    } else {
      browsingHistory.value = [];
    }
  } catch (error) {
    console.error("获取浏览历史失败:", error);
    browsingHistory.value = [];
  }
};

// 地址管理弹窗
const showAddressDialog = ref(false);

// 添加地址弹窗
const addDialogVisible = ref(false);
const addAddressForm = ref({
  recipient: "",
  phone: "",
  province: "",
  city: "",
  district: "",
  detailAddress: "",
  asDefault: 0,
});

// 打开添加地址弹窗
const openAddDialog = () => {
  addAddressForm.value = {
    recipient: "",
    phone: "",
    province: "",
    city: "",
    district: "",
    detailAddress: "",
    asDefault: 0,
  };
  addDialogVisible.value = true;
};

// 添加地址
const addAddress = () => {
  request({
    url: "/user/address",
    method: "post",
    data: {
      recipient: addAddressForm.value.recipient,
      phone: addAddressForm.value.phone,
      province: addAddressForm.value.province,
      city: addAddressForm.value.city,
      district: addAddressForm.value.district,
      detailAddress: addAddressForm.value.detailAddress,
      asDefault: addAddressForm.value.asDefault,
    },
  })
    .then((response: any) => {
      console.log("添加地址成功:", response);
      if (
        response &&
        (response.statusCode === "OK" || response.statusCodeValue === 200)
      ) {
        ElMessage.success("地址添加成功");
        addDialogVisible.value = false;
        // 重新获取地址列表以实时更新
        getAddressList();
      } else {
        ElMessage.error("添加地址失败");
      }
    })
    .catch((error: any) => {
      console.error("添加地址失败:", error);
      ElMessage.error("添加地址失败");
    });
};

// 关闭弹窗
const handleClose = () => {
  showAddressDialog.value = false;
};

// 保存地址更改
const saveAddresses = () => {
  // 这里可以添加保存地址的逻辑
  showAddressDialog.value = false;
};

// 组件挂载时获取地址列表
onMounted(() => {
  loadCurrentUserInfo();
  loadStatsAndPaymentHistory();
  loadBrowsingHistory();
  getAddressList();
});

onUnmounted(() => {
  if (profileAvatarPreview.value) {
    URL.revokeObjectURL(profileAvatarPreview.value);
  }
});
</script>

<style scoped lang="scss">
@use '@/pages/styles/Personal.scss';

.hidden-file-input {
  display: none;
}

:deep(.profile-edit-dialog .el-dialog) {
  border-radius: 18px;
  overflow: hidden;
}

:deep(.profile-edit-dialog .el-dialog__header) {
  background: linear-gradient(135deg, #fff4f6 0%, #fff 100%);
  border-bottom: 1px solid rgba(238, 156, 167, 0.2);
  padding: 18px 22px;
}

:deep(.profile-edit-dialog .el-dialog__title) {
  font-size: 18px;
  font-weight: 700;
  color: #1f2937;
}

:deep(.profile-edit-dialog .el-dialog__body) {
  padding: 20px 22px 10px;
}

:deep(.profile-edit-dialog .el-form-item) {
  margin-bottom: 16px;
}

:deep(.profile-edit-dialog .el-dialog__footer) {
  padding: 14px 22px 20px;
}

.avatar-upload-panel {
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.avatar-preview {
  width: 140px;
  height: 140px;
  border-radius: 16px;
  overflow: hidden;
  border: 1px dashed rgba(238, 156, 167, 0.8);
  background: #fafafa;
  position: relative;
  cursor: pointer;
}

.avatar-preview-image {
  width: 100%;
  height: 100%;
}

.avatar-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #9ca3af;
  font-size: 13px;
}

.avatar-mask {
  position: absolute;
  inset: auto 0 0 0;
  background: rgba(17, 24, 39, 0.55);
  color: #fff;
  font-size: 12px;
  text-align: center;
  padding: 8px 0;
}

.avatar-upload-actions {
  display: flex;
  gap: 10px;
}

.avatar-upload-hint {
  margin: 0;
  font-size: 12px;
  color: #6b7280;
}
</style>
