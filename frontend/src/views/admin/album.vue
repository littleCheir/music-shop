<template>
  <div class="admin-album-container">
    <h2 class="page-title">专辑管理</h2>
    
    <el-card class="album-card">
      <template #header>
        <div class="card-header">
          <h3>专辑列表</h3>
          <el-button type="primary" @click="addAlbumVisible = true">
            添加专辑
          </el-button>
        </div>
      </template>
      
      <!-- 搜索和筛选 -->
      <div class="search-filter-section">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-input
              v-model="searchQuery"
              placeholder="搜索专辑名称"
              prefix-icon="Search"
              @keyup.enter="handleSearch"
            >
              <template #append>
                <el-button type="primary" @click="handleSearch">搜索</el-button>
              </template>
            </el-input>
          </el-col>
        </el-row>
      </div>
      
      <!-- 专辑列表 -->
      <el-table :data="albumList" style="width: 100%">
        <el-table-column prop="albumId" label="专辑ID" width="100" />
        <el-table-column prop="aname" label="专辑名称" width="200" />
        <el-table-column prop="singer" label="歌手" width="150" />
        <el-table-column prop="price" label="价格" width="100" />
        <el-table-column prop="createTime" label="创建时间" width="200" />
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button type="primary" size="small" @click="editAlbum(scope.row)">
              编辑
            </el-button>
            <el-button type="danger" size="small" @click="deleteAlbum(scope.row.albumId)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <div class="pagination-section">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 30]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
    
    <!-- 添加/编辑专辑弹窗 -->
    <el-dialog
      v-model="addAlbumVisible"
      :title="editingAlbum ? '编辑专辑' : '添加专辑'"
      width="500px"
    >
      <el-form :model="albumForm" :rules="albumRules" ref="albumFormRef" label-width="80px">
        <el-form-item label="专辑名称" prop="aname">
          <el-input v-model="albumForm.aname" placeholder="请输入专辑名称" />
        </el-form-item>
        <el-form-item label="歌手" prop="singer">
          <el-input v-model="albumForm.singer" placeholder="请输入歌手名称" />
        </el-form-item>
        <el-form-item label="价格" prop="price">
          <el-input v-model.number="albumForm.price" placeholder="请输入价格" type="number" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="addAlbumVisible = false">取消</el-button>
          <el-button type="primary" @click="saveAlbum">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'

const albumList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchQuery = ref('')

// 添加/编辑专辑
const addAlbumVisible = ref(false)
const editingAlbum = ref(null)
const albumForm = ref({
  aname: '',
  singer: '',
  price: 0
})
const albumFormRef = ref()
const albumRules = {
  aname: [
    { required: true, message: '请输入专辑名称', trigger: 'blur' }
  ],
  singer: [
    { required: true, message: '请输入歌手名称', trigger: 'blur' }
  ],
  price: [
    { required: true, message: '请输入价格', trigger: 'blur' }
  ]
}

// 加载专辑列表
const loadAlbumList = async () => {
  try {
    // 这里应该调用后端API获取专辑列表
    // 暂时使用模拟数据
    albumList.value = [
      { albumId: 1, aname: '专辑一', singer: '孙燕姿', price: 25, createTime: '2025-01-01 10:00:00' },
      { albumId: 2, aname: '专辑二', singer: '林俊杰', price: 25, createTime: '2025-01-02 11:00:00' },
      { albumId: 3, aname: '专辑三', singer: '蔡依林', price: 25, createTime: '2025-01-03 12:00:00' }
    ]
    total.value = albumList.value.length
  } catch (error) {
    console.error('加载专辑列表失败:', error)
    ElMessage.error('加载专辑列表失败')
  }
}

// 搜索
const handleSearch = () => {
  currentPage.value = 1
  loadAlbumList()
}

// 分页处理
const handleSizeChange = (size: number) => {
  pageSize.value = size
  currentPage.value = 1
  loadAlbumList()
}

const handleCurrentChange = (current: number) => {
  currentPage.value = current
  loadAlbumList()
}

// 添加专辑
const addAlbum = () => {
  editingAlbum.value = null
  albumForm.value = {
    aname: '',
    singer: '',
    price: 0
  }
  addAlbumVisible.value = true
}

// 编辑专辑
const editAlbum = (album: any) => {
  editingAlbum.value = album
  albumForm.value = {
    aname: album.aname,
    singer: album.singer,
    price: album.price
  }
  addAlbumVisible.value = true
}

// 保存专辑
const saveAlbum = async () => {
  if (!albumFormRef.value) return
  
  try {
    await albumFormRef.value.validate()
    // 这里应该调用后端API保存专辑
    ElMessage.success(editingAlbum.value ? '编辑专辑成功' : '添加专辑成功')
    addAlbumVisible.value = false
    loadAlbumList()
  } catch (error) {
    console.error('保存专辑失败:', error)
    ElMessage.error('保存专辑失败')
  }
}

// 删除专辑
const deleteAlbum = async (albumId: number) => {
  try {
    // 这里应该调用后端API删除专辑
    ElMessage.success('删除专辑成功')
    loadAlbumList()
  } catch (error) {
    console.error('删除专辑失败:', error)
    ElMessage.error('删除专辑失败')
  }
}

// 初始化
onMounted(() => {
  loadAlbumList()
})
</script>

<style scoped>
.admin-album-container {
  padding: 20px 0;
}

.page-title {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 30px;
  color: var(--text-color);
}

.album-card {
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

.search-filter-section {
  margin-bottom: 20px;
}

.pagination-section {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}

@media screen and (max-width: 768px) {
  .admin-album-container {
    padding: 10px 0;
  }
  
  .page-title {
    font-size: 20px;
    margin-bottom: 20px;
  }
  
  .album-card {
    margin-bottom: 20px;
  }
}
</style>