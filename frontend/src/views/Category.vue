<template>
  <div class="category-container">
    <h2 class="page-title">分类</h2>
    
    <el-row :gutter="20">
      <!-- 分类列表 -->
      <el-col :span="6">
        <el-card class="category-list-card">
          <template #header>
            <div class="card-header">
              <h3>分类列表</h3>
            </div>
          </template>
          <el-menu
            :default-active="activeCategoryId"
            class="category-menu"
            @select="handleCategorySelect"
          >
            <el-menu-item index="">
              <span>全部音乐</span>
            </el-menu-item>
            <el-menu-item 
              v-for="category in categoryList" 
              :key="category.categoryId" 
              :index="category.categoryId.toString()"
            >
              <span>{{ category.cname }}</span>
            </el-menu-item>
          </el-menu>
        </el-card>
      </el-col>
      
      <!-- 音乐列表 -->
      <el-col :span="18">
        <el-card class="music-list-card">
          <template #header>
            <div class="card-header">
              <h3>{{ activeCategoryName }}</h3>
            </div>
          </template>
          <div class="music-list">
            <el-row :gutter="20">
              <el-col :xs="12" :sm="8" :md="6" :lg="4" v-for="music in musicList" :key="music.mid">
                <el-card class="music-card">
                  <template #header>
                    <div class="music-card-header">
                      <h4>{{ music.mname }}</h4>
                    </div>
                  </template>
                  <div class="music-card-body">
                    <p class="singer">{{ music.singer }}</p>
                    <p class="price">¥{{ music.price }}</p>
                    <el-button type="primary" size="small" @click="handleAddToCart(music)" :disabled="cartLoading">
                      加入购物车
                    </el-button>
                    <el-button type="success" size="small" @click="addToCollection(music)">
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
        </el-card>
      </el-col>
    </el-row>
    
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
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getCategoryList } from '../api/category'
import { getMusicList } from '../api/music'
import { addToCart as addToCartApi } from '../api/cart'
import { addMusicToCollection } from '../api/music'

const router = useRouter()
const categoryList = ref([])
const activeCategoryId = ref('')
const musicList = ref([])
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)
const cartLoading = ref(false)

// 音乐详情
const dialogVisible = ref(false)
const currentMusic = ref({})

// 获取当前分类名称
const activeCategoryName = computed(() => {
  if (!activeCategoryId.value) {
    return '全部音乐'
  }
  const category = categoryList.value.find(c => c.categoryId.toString() === activeCategoryId.value)
  return category ? category.cname : '未知分类'
})

// 加载分类列表
const loadCategories = async () => {
  try {
    const res = await getCategoryList()
    if (res.code === 1) {
      categoryList.value = res.data || []
    }
  } catch (error) {
    console.error('加载分类失败:', error)
  }
}

// 加载音乐列表
const loadMusicList = async () => {
  try {
    const params = {
      page: currentPage.value,
      pageSize: pageSize.value,
      categoryId: activeCategoryId.value
    }

    const res = await getMusicList(params)
    if (res.code === 1) {
      musicList.value = res.data.rows || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('加载音乐列表失败:', error)
  }
}

// 选择分类
const handleCategorySelect = (key: string) => {
  activeCategoryId.value = key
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

// 加入购物车
const handleAddToCart = async (music: any) => {
  if (cartLoading.value) return

  try {
    const user = localStorage.getItem('user')
    if (!user) {
      router.push('/login')
      return
    }

    cartLoading.value = true
    const userObj = JSON.parse(user)
    const data = {
      uid: userObj.uid || 1,
      kind: 2,
      moaId: music.mid,
      price: music.price
    }

    const res = await addToCartApi(data)
    if (res.code === 1) {
      ElMessage.success('添加到购物车成功')
    } else {
      ElMessage.error(res.msg || '添加到购物车失败')
    }
  } catch (error) {
    console.error('添加到购物车失败:', error)
    ElMessage.error('添加到购物车失败')
  } finally {
    cartLoading.value = false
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
      uid: userObj.uid || 1,
      kind: 2,
      moaId: music.mid
    }

    const res = await addMusicToCollection(data)
    if (res.code === 1) {
      ElMessage.success('收藏成功')
    } else {
      ElMessage.error(res.msg || '收藏失败')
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
  loadCategories()
  loadMusicList()
})
</script>

<style scoped>
.category-container {
  padding: 20px 0;
}

.page-title {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 30px;
  color: var(--text-color);
}

.category-list-card,
.music-list-card {
  height: 90%;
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

.category-menu {
  border-right: none;
  height: 600px;
  overflow-y: auto;
}

.music-list {
  margin-bottom: 20px;
}

.music-card {
  transition: all 0.3s ease;
}

.music-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.1);
}

.music-card-header h4 {
  margin: 0;
  font-size: 14px;
  font-weight: bold;
}

.music-card-body {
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

.music-card-body .el-button {
  margin-right: 10px;
  margin-top: 10px;
}

.pagination-section {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}

@media screen and (max-width: 768px) {
  .category-container {
    padding: 10px 0;
  }
  
  .page-title {
    font-size: 20px;
    margin-bottom: 20px;
  }
  
  .el-col {
    width: 100%;
  }
  
  .category-list-card {
    margin-bottom: 20px;
  }
  
  .category-menu {
    display: flex;
    overflow-x: auto;
    flex-wrap: nowrap;
  }
  
  .el-menu-item {
    min-width: 100px;
  }
}
</style>
