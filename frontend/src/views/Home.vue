<template>
  <div class="home-container">
    <!-- 搜索栏 -->
    <div class="search-section">
      <el-input
        v-model="searchQuery"
        placeholder="搜索音乐、专辑或歌手"
        prefix-icon="Search"
        @keyup.enter="handleSearch"
      >
        <template #append>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
        </template>
      </el-input>
    </div>

    <!-- 推荐音乐 -->
    <div class="section">
      <h2 class="section-title">推荐音乐</h2>
      <el-row :gutter="20">
        <el-col :xs="12" :sm="8" :md="6" :lg="4" v-for="music in musicList" :key="music.mid">
          <el-card class="music-card">
            <template #header>
              <div class="card-header">
                <h3>{{ music.mname }}</h3>
              </div>
            </template>
            <div class="card-body">
              <p class="singer">{{ music.singer }}</p>
              <p class="price">¥{{ music.price }}</p>
              <el-button type="primary" size="small" @click="addToCart(music, 'music')">
                加入购物车
              </el-button>
              <el-button type="success" size="small" @click="addToCollection(music, 'music')">
                收藏
              </el-button>
              <el-button type="info" size="small" @click="viewMusicDetail(music)">
                查看详情
              </el-button>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 推荐专辑 -->
    <div class="section">
      <h2 class="section-title">推荐专辑</h2>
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
              <el-button type="primary" size="small" @click="addToCart(album, 'album')">
                加入购物车
              </el-button>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 推荐歌手 -->
    <div class="section">
      <h2 class="section-title">推荐歌手</h2>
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
              <el-button type="primary" size="small" @click="navigateTo(`/artist?artistId=${artist.singerId}`)">
                查看详情
              </el-button>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
    
    <!-- 音乐详情弹窗 -->
    <el-dialog
      v-model="dialogVisible"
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
import { getMusicList } from '../api/music'
import { getAlbumList } from '../api/album'
import { getArtistList } from '../api/artist'
import { addToCart } from '../api/cart'
import { addMusicToCollection } from '../api/music'

const router = useRouter()
const searchQuery = ref('')
const musicList = ref([])
const albumList = ref([])
const artistList = ref([])

// 音乐详情
const dialogVisible = ref(false)
const currentMusic = ref({})

// 加载数据
const loadData = async () => {
  try {
    // 加载音乐列表
    const musicRes = await getMusicList({ page: 1, pageSize: 8 })
    if (musicRes.code === 1) {
      musicList.value = musicRes.data.rows || []
    }

    // 加载专辑列表
    const albumRes = await getAlbumList({ page: 1, pageSize: 8 })
    if (albumRes.code === 1) {
      albumList.value = albumRes.data.rows || []
    }

    // 加载歌手列表
    const artistRes = await getArtistList({ page: 1, pageSize: 8 })
    if (artistRes.code === 1) {
      artistList.value = artistRes.data.rows || []
    }
  } catch (error) {
    console.error('加载数据失败:', error)
  }
}

// 搜索
const handleSearch = () => {
  if (searchQuery.value) {
    // 跳转到音乐页面并传递搜索参数
    router.push({ path: '/music', query: { search: searchQuery.value } })
  }
}

// 导航到指定页面
const navigateTo = (path: string) => {
  router.push(path)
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
      kind: type === 'music' ? 2 : 1, // 1表示专辑，2表示音乐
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

// 收藏音乐
const addToCollection = async (music: any) => {
  try {
    const user = localStorage.getItem('user')
    if (!user) {
      router.push('/login')
      return
    }

    const userObj = JSON.parse(user)
    const data = {
      uid: userObj.uid || 1, // 临时ID，实际应该从用户信息中获取
      kind: 2, // 2表示音乐
      moaId: music.mid
    }

    const res = await addMusicToCollection(data)
    if (res.code === 200) {
      ElMessage.success('收藏成功')
    }
  } catch (error) {
    console.error('收藏失败:', error)
    ElMessage.error('收藏失败')
  }
}

// 查看音乐详情
const viewMusicDetail = (music: any) => {
  currentMusic.value = music
  dialogVisible.value = true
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
  loadData()
})
</script>

<style scoped>
.home-container {
  height: 100vh;            /* 占满整个视口高度 */
  overflow-y: auto;         /* 内容超出时显示垂直滚动条 */
  overflow-x: hidden;       /* 隐藏水平滚动条（可选） */
  padding: 20px;            /* 保持原有内边距 */
  box-sizing: border-box;   /* 确保 padding 包含在高度内，避免溢出 */
}

.search-section {
  margin-bottom: 30px;
}

.section {
  margin-bottom: 40px;
}

.section-title {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 20px;
  color: var(--text-color);
}

.music-card, .album-card, .artist-card {
  transition: all 0.3s ease;
}

.music-card:hover, .album-card:hover, .artist-card:hover {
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

.singer, .gender {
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

@media screen and (max-width: 768px) {
  .home-container {
    padding: 10px 0;
  }
  
  .section-title {
    font-size: 20px;
  }
  
  .card-header h3 {
    font-size: 14px;
  }
}
</style>
