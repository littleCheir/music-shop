<template>
  <div class="admin-category-container">
    <h2 class="page-title">分类管理</h2>
    
    <el-card class="category-card">
      <template #header>
        <div class="card-header">
          <h3>分类列表</h3>
          <el-button type="primary" @click="addCategoryVisible = true">
            添加分类
          </el-button>
        </div>
      </template>
      
      <!-- 分类列表 -->
      <el-table :data="categoryList" style="width: 100%">
        <el-table-column prop="categoryId" label="分类ID" width="100" />
        <el-table-column prop="cname" label="分类名称" width="200" />
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button type="primary" size="small" @click="editCategory(scope.row)">
              编辑
            </el-button>
            <el-button type="danger" size="small" @click="deleteCategory(scope.row.categoryId)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <!-- 添加/编辑分类弹窗 -->
    <el-dialog
      v-model="addCategoryVisible"
      :title="editingCategory ? '编辑分类' : '添加分类'"
      width="500px"
    >
      <el-form :model="categoryForm" :rules="categoryRules" ref="categoryFormRef" label-width="80px">
        <el-form-item label="分类名称" prop="cname">
          <el-input v-model="categoryForm.cname" placeholder="请输入分类名称" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="addCategoryVisible = false">取消</el-button>
          <el-button type="primary" @click="saveCategory">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'

const categoryList = ref([])

// 添加/编辑分类
const addCategoryVisible = ref(false)
const editingCategory = ref(null)
const categoryForm = ref({
  cname: ''
})
const categoryFormRef = ref()
const categoryRules = {
  cname: [
    { required: true, message: '请输入分类名称', trigger: 'blur' }
  ]
}

// 加载分类列表
const loadCategoryList = async () => {
  try {
    // 这里应该调用后端API获取分类列表
    // 暂时使用模拟数据
    categoryList.value = [
      { categoryId: 1, cname: '流行' },
      { categoryId: 2, cname: '摇滚' },
      { categoryId: 3, cname: '嘻哈' },
      { categoryId: 4, cname: '古典' },
      { categoryId: 5, cname: '爵士' }
    ]
  } catch (error) {
    console.error('加载分类列表失败:', error)
    ElMessage.error('加载分类列表失败')
  }
}

// 添加分类
const addCategory = () => {
  editingCategory.value = null
  categoryForm.value = {
    cname: ''
  }
  addCategoryVisible.value = true
}

// 编辑分类
const editCategory = (category: any) => {
  editingCategory.value = category
  categoryForm.value = {
    cname: category.cname
  }
  addCategoryVisible.value = true
}

// 保存分类
const saveCategory = async () => {
  if (!categoryFormRef.value) return
  
  try {
    await categoryFormRef.value.validate()
    // 这里应该调用后端API保存分类
    ElMessage.success(editingCategory.value ? '编辑分类成功' : '添加分类成功')
    addCategoryVisible.value = false
    loadCategoryList()
  } catch (error) {
    console.error('保存分类失败:', error)
    ElMessage.error('保存分类失败')
  }
}

// 删除分类
const deleteCategory = async (categoryId: number) => {
  try {
    // 这里应该调用后端API删除分类
    ElMessage.success('删除分类成功')
    loadCategoryList()
  } catch (error) {
    console.error('删除分类失败:', error)
    ElMessage.error('删除分类失败')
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