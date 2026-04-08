<template>
  <div class="artist-container">
    <!-- 搜索 -->
    <div class="search-section">
      <el-input
        v-model="searchQuery"
        placeholder="搜索歌手"
        prefix-icon="Search"
        @keyup.enter="handleSearch"
      >
        <template #append>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
        </template>
      </el-input>
    </div>

    <!-- 歌手列表 -->
    <div class="artist-list-section">
      <el-row :gutter="20">
        <el-col :xs="12" :sm="8" :md="6" :lg="4" v-for="artist in artistList" :key="artist.singerId">
          <el-card class="artist-card">
            <template #header>
              <div class="card-header">
                <h3>{{ artist.sname }}</h3>
              </div>
            </template>
            <div class="card-body">
              <p class="gender">{{ artist.gender === 1 ? '男' : '女' }}</p>
              <el-button type="primary" size="small" @click="viewArtistDetail(artist.singerId)">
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

    <!-- 歌手详情弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="currentArtist.sname"
      width="80%"
    >
      <div v-if="currentArtist.singerId">
        <p><strong>性别：</strong>{{ currentArtist.gender === 1 ? '男' : '女' }}</p>
        <h3>歌手作品</h3>
        <el-tabs>
          <el-tab-pane label="音乐">
            <el-table :data="artistMusicList" style="width: 100%">
              <el-table-column prop="mname" label="歌曲名称" width="300" />
              <el-table-column prop="album" label="专辑" />
              <el-table-column prop="price" label="价格" />
              <el-table-column label="操作">
                <template #default="scope">
                  <el-button type="primary" size="small" @click="addToCart(scope.row)">
                    加入购物车
                  </el-button>
                  <el-button type="info" size="small" @click="viewMusicDetail(scope.row)">
                    查看详情
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>
          <el-tab-pane label="专辑">
            <el-table :data="artistAlbumList" style="width: 100%">
              <el-table-column prop="aname" label="专辑名称" width="300" />
              <el-table-column prop="price" label="价格" />
              <el-table-column label="操作">
                <template #default="scope">
                  <el-button type="primary" size="small" @click="addToCart(scope.row, 'album')">
                    加入购物车
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>
        </el-tabs>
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
import { useRouter, useRoute } from 'vue-router'
import { getArtistList } from '../api/artist'
import { getMusicList } from '../api/music'
import { getAlbumList } from '../api/album'
import { addToCart } from '../api/cart'

const router = useRouter()
const route = useRoute()

const searchQuery = ref('')
const artistList = ref([])
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)

// 歌手详情
const dialogVisible = ref(false)
const currentArtist = ref({})
const artistMusicList = ref([])
const artistAlbumList = ref([])

// 音乐详情
const musicDialogVisible = ref(false)
const currentMusic = ref({})

// 加载歌手列表
const loadArtistList = async () => {
  try {
    const params = {
      page: currentPage.value,
      pageSize: pageSize.value,
      sname: searchQuery.value
    }

    const res = await getArtistList(params)
    if (res.code === 1) {
      artistList.value = res.data.rows || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('加载歌手列表失败:', error)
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

// 查看歌手详情
const viewArtistDetail = async (singerId: number) => {
  try {
    // 先获取歌手信息
    const artistRes = await getArtistList({ singerId })
    if (artistRes.code === 1 && artistRes.data.rows && artistRes.data.rows.length > 0) {
      currentArtist.value = artistRes.data.rows[0]
    }

    // 获取歌手的音乐列表
    const musicRes = await getMusicList({ singerId, page: 1, pageSize: 100 })
    if (musicRes.code === 1) {
      artistMusicList.value = musicRes.data.rows || []
    }

    // 获取歌手的专辑列表
    const albumRes = await getAlbumList({ singerId, page: 1, pageSize: 100 })
    if (albumRes.code === 1) {
      artistAlbumList.value = albumRes.data.rows || []
    }

    dialogVisible.value = true
  } catch (error) {
    console.error('加载歌手详情失败:', error)
  }
}

// 加入购物车
const addToCart = async (item: any, type: string = 'music') => {
  try {
    const user = localStorage.getItem('user')
    if (!user) {
      router.push('/login')
      return
    }

    const userObj = JSON.parse(user)
    const data = {
      uid: userObj.uid || 1, // 临时ID，实际应该从用户信息中获取
      kind: type === 'music' ? 1 : 2, // 1表示音乐，2表示专辑
      moaId: type === 'music' ? item.mid : item.albumId,
      price: item.price
    }

    const res = await addToCart(data)
    if (res.code === 200) {
      ElMessage.success('添加到购物车成功')
    }
  } catch (error) {
    console.error('添加到购物车失败:', error)
    ElMessage.error('添加到购物车失败')
  }
}

// 查看音乐详情
const viewMusicDetail = (music: any) => {
  currentMusic.value = music
  musicDialogVisible.value = true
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
  // 从路由参数中获取歌手ID
  if (route.query.artistId) {
    const artistId = parseInt(route.query.artistId as string)
    if (artistId) {
      viewArtistDetail(artistId)
    }
  }
  loadArtistList()
})
</script>

<style scoped>
.artist-container {
  padding: 20px 0;
}

.search-section {
  margin-bottom: 30px;
}

.artist-list-section {
  margin-bottom: 30px;
}

.artist-card {
  transition: all 0.3s ease;
}

.artist-card:hover {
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

.gender {
  margin: 10px 0;
  color: var(--info-color);
}

.card-body .el-button {
  margin-top: 10px;
}

.pagination-section {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}

@media screen and (max-width: 768px) {
  .artist-container {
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
