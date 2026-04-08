<template>
  <div class="admin-artist-container">
    <h2 class="page-title">歌手管理</h2>
    
    <el-card class="artist-card">
      <template #header>
        <div class="card-header">
          <h3>歌手列表</h3>
          <el-button type="primary" @click="addArtistVisible = true">
            添加歌手
          </el-button>
        </div>
      </template>
      
      <!-- 搜索和筛选 -->
      <div class="search-filter-section">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-input
              v-model="searchQuery"
              placeholder="搜索歌手名称"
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
      
      <!-- 歌手列表 -->
      <el-table :data="artistList" style="width: 100%">
        <el-table-column prop="singerId" label="歌手ID" width="100" />
        <el-table-column prop="sname" label="歌手名称" width="200" />
        <el-table-column prop="gender" label="性别" width="100">
          <template #default="scope">
            {{ scope.row.gender === 1 ? '男' : '女' }}
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="200">
          <template #default="scope">
            {{ formatTime(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button type="primary" size="small" @click="editArtist(scope.row)">
              编辑
            </el-button>
            <el-button type="danger" size="small" @click="deleteArtist(scope.row)">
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
    
    <!-- 添加/编辑歌手弹窗 -->
    <el-dialog
      v-model="addArtistVisible"
      :title="editingArtist ? '编辑歌手' : '添加歌手'"
      width="500px"
    >
      <el-form :model="artistForm" :rules="artistRules" ref="artistFormRef" label-width="80px">
        <el-form-item label="歌手名称" prop="sname">
          <el-input v-model="artistForm.sname" placeholder="请输入歌手名称" />
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-select v-model="artistForm.gender" placeholder="选择性别">
            <el-option label="男" value="1" />
            <el-option label="女" value="2" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="addArtistVisible = false">取消</el-button>
          <el-button type="primary" @click="saveArtist">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { singerApi } from '../../api'

const artistList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchQuery = ref('')

// 添加/编辑歌手
const addArtistVisible = ref(false)
const editingArtist = ref(null)
const artistForm = ref({
  sname: '',
  gender: 1
})
const artistFormRef = ref()
const artistRules = {
  sname: [
    { required: true, message: '请输入歌手名称', trigger: 'blur' }
  ],
  gender: [
    { required: true, message: '请选择性别', trigger: 'blur' }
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

// 加载歌手列表
const loadArtistList = async () => {
  try {
    const response = await singerApi.getSingerList({
      page: currentPage.value,
      pageSize: pageSize.value,
      sname: searchQuery.value
    })
    if (response.code === 1) {
      artistList.value = response.data.rows || []
      total.value = response.data.total || 0
    }
  } catch (error) {
    console.error('加载歌手列表失败:', error)
    ElMessage.error('加载歌手列表失败')
  }
}

// 搜索
const handleSearch = () => {
  currentPage.value = 1
  loadArtistList()
}

// 分页处理
const handleSizeChange = (size: number) => {
  pageSize.value = size
  currentPage.value = 1
  loadArtistList()
}

const handleCurrentChange = (current: number) => {
  currentPage.value = current
  loadArtistList()
}

// 添加歌手
const addArtist = () => {
  editingArtist.value = null
  artistForm.value = {
    sname: '',
    gender: 1
  }
  addArtistVisible.value = true
}

// 编辑歌手
const editArtist = (artist: any) => {
  editingArtist.value = artist
  artistForm.value = {
    sname: artist.sname,
    gender: artist.gender
  }
  addArtistVisible.value = true
}

// 保存歌手
const saveArtist = async () => {
  if (!artistFormRef.value) return
  
  try {
    await artistFormRef.value.validate()
    if (editingArtist.value) {
      // 编辑歌手
      const response = await singerApi.updateSinger({
        singerId: editingArtist.value.singerId,
        ...artistForm.value
      })
      if (response.code === 1) {
        ElMessage.success('编辑歌手成功')
      }
    } else {
      // 添加歌手
      const response = await singerApi.addSinger(artistForm.value)
      if (response.code === 1) {
        ElMessage.success('添加歌手成功')
      }
    }
    addArtistVisible.value = false
    loadArtistList()
  } catch (error) {
    console.error('保存歌手失败:', error)
    ElMessage.error('保存歌手失败')
  }
}

// 删除歌手
const deleteArtist = async (artist: any) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除歌手 "${artist.sname}" 吗？`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )
    const response = await singerApi.deleteSinger([artist.singerId])
    if (response.code === 1) {
      ElMessage.success('删除歌手成功')
      loadArtistList()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除歌手失败:', error)
      ElMessage.error('删除歌手失败')
    }
  }
}

// 初始化
onMounted(() => {
  loadArtistList()
})
</script>

<style scoped>
.admin-artist-container {
  padding: 20px 0;
}

.page-title {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 30px;
  color: var(--text-color);
}

.artist-card {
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
  .admin-artist-container {
    padding: 10px 0;
  }
  
  .page-title {
    font-size: 20px;
    margin-bottom: 20px;
  }
  
  .artist-card {
    margin-bottom: 20px;
  }
}
</style>