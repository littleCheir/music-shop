<template>
  <div class="album-container">
    <!-- 搜索 -->
    <div class="search-section">
      <el-input
        v-model="searchQuery"
        placeholder="搜索专辑"
        prefix-icon="Search"
        @keyup.enter="handleSearch"
      >
        <template #append>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
        </template>
      </el-input>
    </div>

    <!-- 专辑列表 -->
    <div class="album-list-section">
      <el-row :gutter="20">
        <el-col :xs="12" :sm="8" :md="6" :lg="4" v-for="album in albumList" :key="album.albumId">
          <el-card class="album-card">
            <template #header>
              <div class="card-header">
                <h3>{{ album.aname }}</h3>
              </div>
            </template>
            <div class="card-body">
              <p class="singer">{{ album.singer }}</p>
              <p class="price">¥{{ album.price }}</p>
              <el-button type="primary" size="small" @click="handleAddToCart(album)">
                加入购物车
              </el-button>
              <el-button type="info" size="small" @click="viewAlbumDetail(album.albumId)">
                查看详情
              </el-button>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 分页 -->
    <div class="pagination-section">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[12, 24, 36]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        prev-text="上一页"
        next-text="下一页"
        :page-size-options="['12条', '24条', '36条']"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>

    <!-- 专辑详情弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="currentAlbum.aname"
      width="80%"
    >
      <div v-if="currentAlbum.albumId">
        <p><strong>歌手：</strong>{{ currentAlbum.singer }}</p>
        <p><strong>价格：</strong>¥{{ currentAlbum.price }}</p>
        <h3>专辑歌曲</h3>
        <el-table :data="albumMusicList" style="width: 100%">
          <el-table-column prop="mname" label="歌曲名称" width="300" />
          <el-table-column label="时长">
            <template #default="scope">
              {{ formatDuration(scope.row.duration) }}
            </template>
          </el-table-column>
          <el-table-column label="价格">
            <template #default="scope">
              ¥{{ scope.row.price }}
            </template>
          </el-table-column>
          <el-table-column label="操作">
            <template #default="scope">
              <el-button type="primary" size="small" @click="handleAddToCart(scope.row)">
                加入购物车
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-dialog>
    
    <!-- 音乐详情弹窗 -->
    <el-dialog
      v-model="musicDialogVisible"
      :title="currentMusic.mname"
      width="80%"
    >
      <div v-if="currentMusic.mid">
        <p><strong>歌手：</strong>{{ currentMusic.singer }}</p>
        <p><strong>分类：</strong>{{ currentMusic.category }}</p>
        <p><strong>专辑：</strong>{{ currentMusic.album }}</p>
        <p><strong>时长：</strong>{{ formatDuration(currentMusic.duration) }}</p>
        <p><strong>播放量：</strong>{{ currentMusic.playCount }}</p>
        <p><strong>价格：</strong>¥{{ currentMusic.price }}</p>
        <p><strong>创建时间：</strong>{{ formatDate(currentMusic.createTime) }}</p>
        <p><strong>更新时间：</strong>{{ formatDate(currentMusic.updateTime) }}</p>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getAlbumList, getAlbumMusicList } from '../api/album'
import { cartApi } from '../api'
import { getMusicDetail } from '../api/music'

const router = useRouter()
const searchQuery = ref('')
const albumList = ref([])
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)

// 专辑详情
const dialogVisible = ref(false)
const currentAlbum = ref({})
const albumMusicList = ref([])

// 音乐详情
const musicDialogVisible = ref(false)
const currentMusic = ref({})

// 加载专辑列表
const loadAlbumList = async () => {
  try {
    const params = {
      page: currentPage.value,
      pageSize: pageSize.value,
      aname: searchQuery.value
    }

    const res = await getAlbumList(params)
    if (res.code === 1) {
      albumList.value = res.data.rows || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('加载专辑列表失败:', error)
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

// 查看专辑详情
const viewAlbumDetail = async (albumId: number) => {
  try {
    // 先获取专辑信息
    const albumRes = await getAlbumList({ albumId })
    if (albumRes.code === 1 && albumRes.data.rows && albumRes.data.rows.length > 0) {
      currentAlbum.value = albumRes.data.rows[0]
    }

    // 获取专辑歌曲列表
    const musicRes = await getAlbumMusicList(albumId)
    if (musicRes.code === 1) {
      albumMusicList.value = musicRes.data || []
    }

    dialogVisible.value = true
  } catch (error) {
    console.error('加载专辑详情失败:', error)
  }
}

// 加入购物车
const handleAddToCart = async (item: any) => {
  try {
    const user = localStorage.getItem('user')
    if (!user) {
      router.push('/login')
      return
    }

    const userObj = JSON.parse(user)
    const isMusic = item.mid !== undefined && item.mid !== null
    const moaId = isMusic ? item.mid : item.albumId
    
    if (!moaId) {
      ElMessage.error('商品ID不能为空')
      return
    }

    const data = {
      uid: userObj.uid || 1,
      kind: isMusic ? 2 : 1,
      moaId: moaId,
      price: item.price
    }

    const res = await cartApi.addToCart(data)
    if (res.code === 1) {
      ElMessage.success('添加到购物车成功')
    } else {
      ElMessage.error(res.msg || '添加到购物车失败')
    }
  } catch (error) {
    console.error('添加到购物车失败:', error)
    ElMessage.error('添加到购物车失败')
  }
}

// 查看音乐详情
const viewMusicDetail = async (music: any) => {
  try {
    const res = await getMusicDetail(music.mid)
    if (res.code === 1 && res.data) {
      currentMusic.value = res.data
    } else {
      currentMusic.value = music
    }
    musicDialogVisible.value = true
  } catch (error) {
    console.error('加载音乐详情失败:', error)
    currentMusic.value = music
    musicDialogVisible.value = true
  }
}

// 格式化时长
const formatDuration = (seconds: number) => {
  const minutes = Math.floor(seconds / 60)
  const remainingSeconds = seconds % 60
  return `${minutes}:${remainingSeconds.toString().padStart(2, '0')}`
}

// 格式化日期
const formatDate = (dateArray: number[]) => {
  if (!dateArray || dateArray.length < 3) return ''
  const [year, month, day, hour = 0, minute = 0, second = 0] = dateArray
  return `${year}-${month.toString().padStart(2, '0')}-${day.toString().padStart(2, '0')} ${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}:${second.toString().padStart(2, '0')}`
}

// 初始化
onMounted(() => {
  loadAlbumList()
})
</script>

<style scoped>
.album-container {
  padding: 20px 0;
}

.search-section {
  margin-bottom: 30px;
}

.album-list-section {
  margin-bottom: 30px;
}

.album-card {
  transition: all 0.3s ease;
}

.album-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.1);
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

.card-body {
  padding: 15px 0;
}

.singer {
  margin: 10px 0;
  color: var(--info-color);
}

.price {
  margin: 10px 0;
  font-weight: bold;
  color: var(--danger-color);
}

.card-body .el-button {
  margin-right: 10px;
  margin-top: 10px;
}

.pagination-section {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}

@media screen and (max-width: 768px) {
  .album-container {
    padding: 10px 0;
  }
  
  .search-section {
    margin-bottom: 20px;
  }
  
  .card-header h3 {
    font-size: 14px;
  }
}
</style>
