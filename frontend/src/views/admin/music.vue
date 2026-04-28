<template>
  <div class="admin-music-container">
    <h2 class="page-title">音乐管理</h2>
    
    <el-card class="music-card">
      <template #header>
        <div class="card-header">
          <h3>音乐列表</h3>
          <el-button type="primary" @click="addMusicVisible = true">
            添加音乐
          </el-button>
        </div>
      </template>
      
      <!-- 搜索和筛选 -->
      <div class="search-filter-section">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-input
              v-model="searchQuery"
              placeholder="搜索音乐名称"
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
      
      <!-- 音乐列表 -->
      <el-table :data="musicList" style="width: 100%">
        <el-table-column prop="mid" label="音乐ID" width="100" />
        <el-table-column prop="mname" label="音乐名称" width="200" />
        <el-table-column prop="singer" label="歌手" width="150" />
        <el-table-column prop="category" label="分类" width="150" />
        <el-table-column prop="album" label="专辑" width="150" />
        <el-table-column prop="price" label="价格" width="100" />
        <el-table-column prop="playCount" label="播放量" width="100" />
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button type="primary" size="small" @click="editMusic(scope.row)">
              编辑
            </el-button>
            <el-button type="danger" size="small" @click="deleteMusic(scope.row)">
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
    
    <!-- 添加/编辑音乐弹窗 -->
    <el-dialog
      v-model="addMusicVisible"
      :title="editingMusic ? '编辑音乐' : '添加音乐'"
      width="600px"
    >
      <el-form :model="musicForm" :rules="musicRules" ref="musicFormRef" label-width="80px">
        <el-form-item label="音乐名称" prop="mname">
          <el-input v-model="musicForm.mname" placeholder="请输入音乐名称" />
        </el-form-item>
        <el-form-item label="歌手" prop="singerId">
          <el-select v-model="musicForm.singerId" placeholder="请选择歌手" clearable>
            <el-option
              v-for="singer in singerList"
              :key="singer.singerId"
              :label="singer.sname"
              :value="singer.singerId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="musicForm.categoryId" placeholder="请选择分类" clearable>
            <el-option
              v-for="category in categoryList"
              :key="category.categoryId"
              :label="category.cname"
              :value="category.categoryId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="专辑" prop="albumId">
          <el-select v-model="musicForm.albumId" placeholder="请选择专辑" clearable>
            <el-option
              v-for="album in albumList"
              :key="album.albumId"
              :label="album.aname"
              :value="album.albumId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="时长" prop="duration">
          <el-input v-model.number="musicForm.duration" placeholder="请输入时长（秒）" type="number" />
        </el-form-item>
        <el-form-item label="价格" prop="price">
          <el-input v-model.number="musicForm.price" placeholder="请输入价格" type="number" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="addMusicVisible = false">取消</el-button>
          <el-button type="primary" @click="saveMusic">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { musicApi, singerApi, categoryApi, albumApi } from '../../api'

const musicList = ref([])
const singerList = ref([])
const categoryList = ref([])
const albumList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchQuery = ref('')

// 添加/编辑音乐
const addMusicVisible = ref(false)
const editingMusic = ref(null)
const musicForm = ref({
  mname: '',
  singerId: null as number | null,
  categoryId: null as number | null,
  albumId: null as number | null,
  duration: 0,
  price: 0
})
const musicFormRef = ref()
const musicRules = {
  mname: [
    { required: true, message: '请输入音乐名称', trigger: 'blur' }
  ],
  singerId: [
    { required: true, message: '请选择歌手', trigger: 'change' }
  ],
  categoryId: [
    { required: true, message: '请选择分类', trigger: 'change' }
  ],
  albumId: [
    { required: true, message: '请选择专辑', trigger: 'change' }
  ],
  duration: [
    { required: true, message: '请输入时长', trigger: 'blur' }
  ],
  price: [
    { required: true, message: '请输入价格', trigger: 'blur' }
  ]
}

// 加载音乐列表
const loadMusicList = async () => {
  try {
    const response = await musicApi.getMusicList({
      page: currentPage.value,
      pageSize: pageSize.value,
      mname: searchQuery.value
    })
    if (response.code === 1) {
      musicList.value = response.data.rows || []
      total.value = response.data.total || 0
    }
  } catch (error) {
    console.error('加载音乐列表失败:', error)
    ElMessage.error('加载音乐列表失败')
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

// 加载分类列表
const loadCategoryList = async () => {
  try {
    const response = await categoryApi.getCategoryList()
    if (response.code === 1) {
      categoryList.value = response.data || []
    }
  } catch (error) {
    console.error('加载分类列表失败:', error)
  }
}

// 加载专辑列表
const loadAlbumList = async () => {
  try {
    const response = await albumApi.getAlbumList({ page: 1, pageSize: 100 })
    if (response.code === 1) {
      albumList.value = response.data.rows || []
    }
  } catch (error) {
    console.error('加载专辑列表失败:', error)
  }
}

// 搜索
const handleSearch = () => {
  currentPage.value = 1
  loadMusicList()
}

// 分页处理
const handleSizeChange = (size: number) => {
  pageSize.value = size
  currentPage.value = 1
  loadMusicList()
}

const handleCurrentChange = (current: number) => {
  currentPage.value = current
  loadMusicList()
}

// 添加音乐
const addMusic = () => {
  editingMusic.value = null
  musicForm.value = {
    mname: '',
    singerId: null as number | null,
    categoryId: null as number | null,
    albumId: null as number | null,
    duration: 0,
    price: 0
  }
  addMusicVisible.value = true
}

// 编辑音乐
const editMusic = (music: any) => {
  editingMusic.value = music
  musicForm.value = {
    mname: music.mname,
    singerId: music.singerId || null,
    categoryId: music.categoryId || null,
    albumId: music.albumId || null,
    duration: music.duration,
    price: music.price
  }
  addMusicVisible.value = true
}

// 保存音乐
const saveMusic = async () => {
  if (!musicFormRef.value) return
  
  try {
    await musicFormRef.value.validate()
    if (editingMusic.value) {
      // 编辑音乐
      const response = await musicApi.updateMusic({
        mid: editingMusic.value.mid,
        ...musicForm.value
      })
      if (response.code === 1) {
        ElMessage.success('编辑音乐成功')
      }
    } else {
      // 添加音乐
      const response = await musicApi.addMusic(musicForm.value)
      if (response.code === 1) {
        ElMessage.success('添加音乐成功')
      }
    }
    addMusicVisible.value = false
    loadMusicList()
  } catch (error) {
    console.error('保存音乐失败:', error)
    ElMessage.error('保存音乐失败')
  }
}

// 删除音乐
const deleteMusic = async (music: any) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除音乐 "${music.mname}" 吗？`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )
    const response = await musicApi.deleteMusic([music.mid])
    if (response.code === 1) {
      ElMessage.success('删除音乐成功')
      loadMusicList()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除音乐失败:', error)
      ElMessage.error('删除音乐失败')
    }
  }
}

// 初始化
onMounted(() => {
  loadMusicList()
  loadSingerList()
  loadCategoryList()
  loadAlbumList()
})
</script>

<style scoped>
.admin-music-container {
  padding: 20px 0;
}

.page-title {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 30px;
  color: var(--text-color);
}

.music-card {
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
  .admin-music-container {
    padding: 10px 0;
  }
  
  .page-title {
    font-size: 20px;
    margin-bottom: 20px;
  }
  
  .music-card {
    margin-bottom: 20px;
  }
}
</style>