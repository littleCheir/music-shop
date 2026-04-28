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
        <el-table-column label="创建时间" width="200">
          <template #default="scope">
            {{ formatTime(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button type="primary" size="small" @click="editAlbum(scope.row)">
              编辑
            </el-button>
            <el-button type="danger" size="small" @click="deleteAlbum(scope.row)">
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
        <el-form-item label="歌手" prop="singerId">
          <el-select v-model="albumForm.singerId" placeholder="请选择歌手" clearable>
            <el-option
              v-for="singer in singerList"
              :key="singer.singerId"
              :label="singer.sname"
              :value="singer.singerId"
            />
          </el-select>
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
import { ElMessage, ElMessageBox } from 'element-plus'
import { albumApi, singerApi } from '../../api'

const albumList = ref([])
const singerList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchQuery = ref('')

// 添加/编辑专辑
const addAlbumVisible = ref(false)
const editingAlbum = ref(null)
const albumForm = ref({
  aname: '',
  singerId: null as number | null,
  price: 0
})
const albumFormRef = ref()
const albumRules = {
  aname: [
    { required: true, message: '请输入专辑名称', trigger: 'blur' }
  ],
  singerId: [
    { required: true, message: '请选择歌手', trigger: 'change' }
  ],
  price: [
    { required: true, message: '请输入价格', trigger: 'blur' }
  ]
}

// 格式化时间
const formatTime = (timeArray: number[] | string | null) => {
  if (!timeArray) {
    return ''
  }
  
  // 如果是字符串，直接返回
  if (typeof timeArray === 'string') {
    return timeArray
  }
  
  // 如果是数组，转换为时间格式
  if (timeArray.length !== 6) {
    return ''
  }
  const [year, month, day, hour, minute, second] = timeArray
  return `${year}-${String(month).padStart(2, '0')}-${String(day).padStart(2, '0')} ${String(hour).padStart(2, '0')}:${String(minute).padStart(2, '0')}:${String(second).padStart(2, '0')}`
}

// 加载专辑列表
const loadAlbumList = async () => {
  try {
    const response = await albumApi.getAlbumList({
      page: currentPage.value,
      pageSize: pageSize.value,
      aname: searchQuery.value
    })
    if (response.code === 1) {
      albumList.value = response.data.rows || []
      total.value = response.data.total || 0
    }
  } catch (error) {
    console.error('加载专辑列表失败:', error)
    ElMessage.error('加载专辑列表失败')
  }
}

// 加载歌手列表
const loadSingerList = async () => {
  try {
    const response = await singerApi.getSingerList({ page: 1, pageSize: 100 })
    if (response.code === 1) {
      singerList.value = response.data.rows || []
    }
  } catch (error) {
    console.error('加载歌手列表失败:', error)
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
    singerId: null as number | null,
    price: 0
  }
  addAlbumVisible.value = true
}

// 编辑专辑
const editAlbum = (album: any) => {
  editingAlbum.value = album
  albumForm.value = {
    aname: album.aname,
    singerId: album.singerId || null,
    price: album.price
  }
  addAlbumVisible.value = true
}

// 保存专辑
const saveAlbum = async () => {
  if (!albumFormRef.value) return
  
  try {
    await albumFormRef.value.validate()
    if (editingAlbum.value) {
      // 编辑专辑
      const response = await albumApi.updateAlbum({
        albumId: editingAlbum.value.albumId,
        ...albumForm.value
      })
      if (response.code === 1) {
        ElMessage.success('编辑专辑成功')
      }
    } else {
      // 添加专辑
      const response = await albumApi.addAlbum(albumForm.value)
      if (response.code === 1) {
        ElMessage.success('添加专辑成功')
      }
    }
    addAlbumVisible.value = false
    loadAlbumList()
  } catch (error) {
    console.error('保存专辑失败:', error)
    ElMessage.error('保存专辑失败')
  }
}

// 删除专辑
const deleteAlbum = async (album: any) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除专辑 "${album.aname}" 吗？`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )
    const response = await albumApi.deleteAlbum(album.albumId)
    if (response.code === 1) {
      ElMessage.success('删除专辑成功')
      loadAlbumList()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除专辑失败:', error)
      ElMessage.error('删除专辑失败')
    }
  }
}

// 初始化
onMounted(() => {
  loadAlbumList()
  loadSingerList()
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