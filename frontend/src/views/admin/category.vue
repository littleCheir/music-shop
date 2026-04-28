<template>
  <div class="admin-category-container">
    <h2 class="page-title">分类管理</h2>
    
    <el-card class="category-card">
      <template #header>
        <div class="card-header">
          <h3>分类列表</h3>
          <el-button type="primary" @click="openAddCategory">
            添加分类
          </el-button>
        </div>
      </template>
      
      <!-- 修复：去掉冒号，纯CSS写法 -->
      <el-table 
        :data="categoryList" 
        style="width: 100%"
        max-height="calc(100vh - 260px)"
      >
        <el-table-column prop="categoryId" label="分类ID" width="100" />
        <el-table-column prop="cname" label="分类名称" width="200" />
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button type="primary" size="small" @click="openEditCategory(scope.row)">
              编辑
            </el-button>
            <el-button type="danger" size="small" @click="deleteCategory(scope.row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <!-- 添加分类弹窗 -->
    <el-dialog
      v-model="addCategoryVisible"
      title="添加分类"
      width="500px"
    >
      <el-form :model="addCategoryForm" :rules="categoryRules" ref="addCategoryFormRef" label-width="80px">
        <el-form-item label="分类名称" prop="cname">
          <el-input v-model="addCategoryForm.cname" placeholder="请输入分类名称" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="closeAddCategory">取消</el-button>
          <el-button type="primary" @click="handleAddCategory">确定</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 编辑分类弹窗 -->
    <el-dialog
      v-model="editCategoryVisible"
      title="编辑分类"
      width="500px"
    >
      <el-form :model="editCategoryForm" :rules="categoryRules" ref="editCategoryFormRef" label-width="80px">
        <el-form-item label="分类名称" prop="cname">
          <el-input v-model="editCategoryForm.cname" placeholder="请输入分类名称" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="closeEditCategory">取消</el-button>
          <el-button type="primary" @click="handleEditCategory">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { categoryApi } from '../../api'

const categoryList = ref([])

// 添加分类相关
const addCategoryVisible = ref(false)
const addCategoryForm = ref({
  cname: ''
})
const addCategoryFormRef = ref()

// 编辑分类相关
const editCategoryVisible = ref(false)
const editingCategoryId = ref(null)
const editCategoryForm = ref({
  cname: ''
})
const editCategoryFormRef = ref()

// 表单验证规则
const categoryRules = {
  cname: [
    { required: true, message: '请输入分类名称', trigger: 'blur' }
  ]
}

// 加载分类列表
const loadCategoryList = async () => {
  try {
    const response = await categoryApi.getCategoryList()
    if (response.code === 1) {
      categoryList.value = response.data || []
    }
  } catch (error) {
    console.error('加载分类列表失败:', error)
    ElMessage.error('加载分类列表失败')
  }
}

// 打开添加分类弹窗
const openAddCategory = () => {
  addCategoryForm.value = {
    cname: ''
  }
  addCategoryVisible.value = true
}

// 关闭添加分类弹窗
const closeAddCategory = () => {
  addCategoryVisible.value = false
}

// 处理添加分类
const handleAddCategory = async () => {
  if (!addCategoryFormRef.value) return
  
  try {
    await addCategoryFormRef.value.validate()
    const response = await categoryApi.addCategory(addCategoryForm.value)
    if (response.code === 1) {
      ElMessage.success('添加分类成功')
      closeAddCategory()
      loadCategoryList()
    } else {
      ElMessage.error(response.msg || '添加分类失败')
    }
  } catch (error) {
    console.error('添加分类失败:', error)
    ElMessage.error('添加分类失败')
  }
}

// 打开编辑分类弹窗
const openEditCategory = (category: any) => {
  editingCategoryId.value = category.categoryId
  editCategoryForm.value = {
    cname: category.cname
  }
  editCategoryVisible.value = true
}

// 关闭编辑分类弹窗
const closeEditCategory = () => {
  editCategoryVisible.value = false
}

// 处理编辑分类
const handleEditCategory = async () => {
  if (!editCategoryFormRef.value) return
  
  try {
    await editCategoryFormRef.value.validate()
    const response = await categoryApi.updateCategory({
      categoryId: editingCategoryId.value,
      ...editCategoryForm.value
    })
    if (response.code === 1) {
      ElMessage.success('编辑分类成功')
      closeEditCategory()
      loadCategoryList()
    } else {
      ElMessage.error(response.msg || '编辑分类失败')
    }
  } catch (error) {
    console.error('编辑分类失败:', error)
    ElMessage.error('编辑分类失败')
  }
}

// 删除分类
const deleteCategory = async (category: any) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除分类 "${category.cname}" 吗？`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )
    const response = await categoryApi.deleteCategory([category.categoryId])
    if (response.code === 1) {
      ElMessage.success('删除分类成功')
      loadCategoryList()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除分类失败:', error)
      ElMessage.error('删除分类失败')
    }
  }
}

// 初始化
onMounted(() => {
  loadCategoryList()
})
</script>

<style scoped>
.admin-category-container {
  padding: 20px 0;
}

.page-title {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 30px;
  color: var(--text-color);
}

.category-card {
  margin-bottom: 30px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: bold;
}

/* 自定义表格滚动条样式 */
:deep(.el-table__body-wrapper) {
  scrollbar-width: thin;
  scrollbar-color: #c0c4cc #f5f7fa;
}
:deep(.el-table__body-wrapper::-webkit-scrollbar) {
  width: 6px;
  height: 6px;
}
:deep(.el-table__body-wrapper::-webkit-scrollbar-thumb) {
  background: #c0c4cc;
  border-radius: 3px;
}
:deep(.el-table__body-wrapper::-webkit-scrollbar-thumb:hover) {
  background: #909399;
}
:deep(.el-table__body-wrapper::-webkit-scrollbar-track) {
  background: #f5f7fa;
  border-radius: 3px;
}

@media screen and (max-width: 768px) {
  .admin-category-container {
    padding: 10px 0;
  }
  
  .page-title {
    font-size: 20px;
    margin-bottom: 20px;
  }
  
  .category-card {
    margin-bottom: 20px;
  }
}
</style>