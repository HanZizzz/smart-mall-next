<template>
  <div class="admin-page">
    <AdminNavbar />
    <div class="admin-categories">
      <div class="categories-header">
        <h1 class="header-title">分类管理</h1>
        <p class="header-subtitle">管理商品分类，支持树形结构展示</p>
      </div>

      <div class="categories-toolbar">
        <el-button type="primary" @click="handleAddCategory">
          <el-icon><Plus /></el-icon>
          添加分类
        </el-button>
        <el-button type="success" @click="handleRefresh">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
      </div>

      <div class="categories-table">
        <el-table
          :data="categories"
          row-key="id"
          border
          :tree-props="{ children: 'children', hasChildren: '!leaf' }"
        >
          <el-table-column prop="name" label="分类名称" min-width="100" />
          <el-table-column prop="icon" label="图标" width="100">
            <template #default="{ row }">
              <img
                v-if="row.icon"
                :src="`${VITE_IMG_BASE_URL}${row.icon}`"
                class="category-icon"
              />
              <el-icon v-else class="no-icon-icon"><Picture /></el-icon>
            </template>
          </el-table-column>
          <el-table-column prop="level" label="级别" width="80" />
          <el-table-column prop="parentName" label="父分类" width="150" />
          <el-table-column prop="sort" label="排序" width="80" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-switch
                v-model="row.status"
                :active-value="1"
                :inactive-value="0"
                @change="handleToggleStatus(row)"
              />
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="180">
            <template #default="{ row }">
              {{ formatDateTime(row.createTime) }}
            </template>
          </el-table-column>
          <el-table-column prop="updateTime" label="更新时间" width="180">
            <template #default="{ row }">
              {{ formatDateTime(row.updateTime) }}
            </template>
          </el-table-column>
          <el-table-column fixed="right" label="操作" width="200">
            <template #default="{ row }">
              <el-button type="primary" size="small" @click="handleEditCategory(row)">
                编辑
              </el-button>
              <el-button type="danger" size="small" @click="handleDeleteCategory(row)">
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <!-- 添加/编辑分类弹窗 -->
      <el-dialog
        v-model="dialogVisible"
        :title="isEdit ? '编辑分类' : '添加分类'"
        width="600px"
        class="add-category-modal"
        :close-on-click-modal="false"
      >
        <div class="category-form">
          <el-form
            ref="categoryFormRef"
            :model="categoryForm"
            :rules="categoryFormRules"
            label-width="100px"
          >
            <el-form-item label="分类名称" prop="name">
              <el-input
                v-model="categoryForm.name"
                placeholder="请输入分类名称"
                maxlength="50"
                show-word-limit
              />
            </el-form-item>

            <el-form-item label="父分类" prop="parentId">
              <el-select v-model="categoryForm.parentId" placeholder="请选择父分类">
                <el-option label="顶级分类" :value="0" />
                <el-option
                  v-for="category in categories"
                  :key="category.id"
                  :label="category.name"
                  :value="category.id"
                />
              </el-select>
            </el-form-item>

            <el-form-item label="排序" prop="sort">
              <el-input-number
                v-model="categoryForm.sort"
                :min="0"
                :max="100"
                placeholder="请输入排序"
                style="width: 100%"
              />
            </el-form-item>

            <el-form-item label="分类等级" prop="level">
              <el-input-number
                v-model="categoryForm.level"
                :min="1"
                :max="3"
                placeholder="请输入分类等级"
                style="width: 100%"
              />
            </el-form-item>

            <el-form-item label="图标" prop="icon">
              <el-upload
                class="avatar-uploader"
                :action="''"
                :show-file-list="false"
                :auto-upload="false"
                :on-change="handleIconChange"
              >
                <img
                  v-if="categoryForm.icon"
                  :src="
                    categoryForm.icon.startsWith('data:')
                      ? categoryForm.icon
                      : categoryForm.icon.startsWith('http')
                      ? categoryForm.icon
                      : `${VITE_IMG_BASE_URL}${categoryForm.icon}`
                  "
                  class="avatar"
                />
                <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
              </el-upload>
            </el-form-item>

            <el-form-item label="状态" prop="status">
              <el-radio-group v-model="categoryForm.status">
                <el-radio :value="1">启用</el-radio>
                <el-radio :value="0">禁用</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-form>
        </div>
        <template #footer>
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit" :loading="submitLoading">
            {{ isEdit ? "保存" : "添加" }}
          </el-button>
        </template>
      </el-dialog>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import { Plus, Refresh, Picture } from "@element-plus/icons-vue";
import adminRequest from "@/admin/utils/request";
import AdminNavbar from "@/pages/admin/component/AdminNavbar.vue";

// 定义分类接口
interface Category {
  id: string;
  name: string;
  parentId: number;
  parentName: string;
  level: number;
  sort: number;
  icon: string;
  status: number;
  createTime: string;
  updateTime: string;
  children: Category[];
  leaf: boolean;
}

// 定义分类表单接口
interface CategoryForm {
  id?: string;
  name: string;
  parentId: number | null;
  level: number;
  sort: number;
  icon: string;
  status: number;
  iconFile?: File;
}

const loading = ref(false);
const submitLoading = ref(false);
const categories = ref<Category[]>([]);
const isEdit = ref(false);
const dialogVisible = ref(false);
const categoryFormRef = ref();

// 环境变量
const VITE_IMG_BASE_URL = import.meta.env.VITE_IMG_BASE_URL;

// 格式化时间
const formatDateTime = (dateStr: string): string => {
  if (!dateStr) return "";
  const date = new Date(dateStr);
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, "0");
  const day = String(date.getDate()).padStart(2, "0");
  const hours = String(date.getHours()).padStart(2, "0");
  const minutes = String(date.getMinutes()).padStart(2, "0");
  const seconds = String(date.getSeconds()).padStart(2, "0");
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
};

// 表单
const categoryForm = reactive<CategoryForm>({
  name: "",
  parentId: null,
  level: 1,
  sort: 0,
  icon: "",
  status: 1,
  iconFile: undefined,
});

// 表单验证规则
const categoryFormRules = {
  name: [
    { required: true, message: "请输入分类名称", trigger: "blur" },
    { min: 1, max: 50, message: "长度在 1 到 50 个字符", trigger: "blur" },
  ],
};

// 获取分类列表
const fetchCategories = async () => {
  try {
    const response = await adminRequest.get("/product/tree-category", {
      params: {
        pageNum: 1,
        pageSize: 20,
      },
    });
    categories.value = (response as any).records;
  } catch (error) {
    console.error("获取分类列表失败:", error);
  }
};

// 刷新
const handleRefresh = () => {
  fetchCategories();
};

// 添加分类
const handleAddCategory = () => {
  isEdit.value = false;
  resetForm();
  dialogVisible.value = true;
};

// 编辑分类
const handleEditCategory = (category: Category) => {
  isEdit.value = true;
  dialogVisible.value = true;
  Object.assign(categoryForm, category);
  // 处理父分类ID，如果为null则保持null（顶级分类）
  categoryForm.parentId = category.parentId ?? null;
  // 编辑时，iconFile初始化为undefined，只有当用户选择新文件时才会设置
  categoryForm.iconFile = undefined;
  if (categoryFormRef.value) {
    categoryFormRef.value.clearValidate();
  }
};

// 删除分类
const handleDeleteCategory = async (category: Category) => {
  try {
    await ElMessageBox.confirm(`确定要删除分类 "${category.name}" 吗？`, "删除提示", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    });
    await adminRequest.delete(`/product/category/${category.id}`);
    ElMessage.success("分类删除成功");
    fetchCategories();
  } catch (error) {
    if (error !== "cancel") {
      console.error("删除分类失败:", error);
      ElMessage.error("删除分类失败");
    }
  }
};

// 切换分类状态
const handleToggleStatus = async (category: Category) => {
  const oldStatus = category.status === 1 ? 0 : 1;
  const newStatus = category.status;

  try {
    // 后端使用 @ModelAttribute 接收，状态切换也按 form-data 传参
    const formData = new FormData();
    formData.append("id", String(category.id));
    formData.append("status", String(newStatus));
    formData.append("sort", String(category.sort ?? 0));

    await adminRequest.put(`/product/category`, formData);
    ElMessage.success("分类状态切换成功");
    fetchCategories();
  } catch (error) {
    // 回滚状态
    category.status = oldStatus;
    console.error("切换分类状态失败:", error);
    ElMessage.error("切换分类状态失败");
  }
};

// 图标文件选择回调
const handleIconChange = (file: any, fileList: any[]) => {
  // 检查文件是否存在
  if (!file || !file.raw) {
    ElMessage.error("请选择有效的图片文件");
    return false;
  }

  const rawFile = file.raw;
  const isImage = rawFile.type.startsWith("image/");
  const isLt2M = rawFile.size / 1024 / 1024 < 10;

  if (!isImage) {
    ElMessage.error("请上传图片格式文件");
    return false;
  }
  if (!isLt2M) {
    ElMessage.error("图片大小不能超过 10MB");
    return false;
  }

  // 保存文件到表单
  categoryForm.iconFile = rawFile;
  // 预览图片
  const reader = new FileReader();
  reader.onload = (e) => {
    categoryForm.icon = e.target?.result as string;
  };
  reader.readAsDataURL(rawFile);
};

// 提交表单
const handleSubmit = async () => {
  if (!categoryFormRef.value) return;

  try {
    await categoryFormRef.value.validate();
    submitLoading.value = true;

    // 创建FormData对象
    const formData = new FormData();
    // 遍历表单字段
    const formKeys = Object.keys(categoryForm) as Array<keyof CategoryForm>;
    for (const key of formKeys) {
      if (categoryForm[key] !== undefined && key !== "iconFile") {
        // 对于parentId，如果是null或0则传空字符串
        if (
          key === "parentId" &&
          (categoryForm[key] === null || categoryForm[key] === 0)
        ) {
          // 传空字符串才能成功
          formData.append("parentId", "");
        } else if (key === "icon" && categoryForm.iconFile) {
          // 如果用户选择了新文件，则不上传旧的icon字段
          continue;
        } else if (key === "icon" && categoryForm.icon.startsWith("data:")) {
          // 如果icon是DataURL，则不上传
          continue;
        } else {
          formData.append(key, categoryForm[key] as string);
        }
      }
    }
    // 添加图标文件
    if (categoryForm.iconFile) {
      formData.append("iconFile", categoryForm.iconFile);
    }

    if (isEdit.value) {
      // 上传表单
      await adminRequest.put("/product/category", formData);
      ElMessage.success("分类更新成功");
    } else {
      // 上传表单
      await adminRequest.post("/product/category", formData);
      ElMessage.success("分类添加成功");
    }

    dialogVisible.value = false;
    fetchCategories();
  } catch (error: any) {
    console.error("保存分类失败:", error);
    if (error.response?.data?.message) {
      ElMessage.error(error.response.data.message);
    } else if (error.message) {
      ElMessage.error(error.message);
    } else {
      ElMessage.error("保存分类失败");
    }
  } finally {
    submitLoading.value = false;
  }
};

// 重置表单
const resetForm = () => {
  Object.assign(categoryForm, {
    name: "",
    parentId: null,
    level: 1,
    sort: 0,
    icon: "",
    status: 1,
    iconFile: undefined,
  });
  if (categoryFormRef.value) {
    categoryFormRef.value.clearValidate();
  }
};

onMounted(() => {
  fetchCategories();
});
</script>

<style lang="scss">
@import "../styles/categories.scss";

.avatar-uploader {
  .avatar {
    width: 100px;
    height: 100px;
    border-radius: 8px;
  }

  .avatar-uploader-icon {
    width: 100px;
    height: 100px;
    border: 1px dashed #ccc;
    border-radius: 8px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 24px;
    color: #999;
    cursor: pointer;
  }
}

.category-icon {
  width: 40px;
  height: 40px;
  border-radius: 4px;
  object-fit: cover;
}

.no-icon-icon {
  font-size: 24px;
  color: #999;
}
</style>
