<template>
  <div class="profile-container">
    <h2 class="page-title">个人中心</h2>
    
    <div v-if="isLoggedIn">
      <!-- 用户信息 -->
      <el-card class="user-info-card">
        <template #header>
          <div class="card-header">
            <h3>用户信息</h3>
          </div>
        </template>
        <div class="user-info">
          <p><strong>用户名：</strong>{{ userInfo.username }}</p>
          <el-button type="primary" @click="changePasswordVisible = true">
            修改密码
          </el-button>
        </div>
      </el-card>

      <el-tabs v-model="activeTab" class="profile-tabs">
        <el-tab-pane label="我的订单" name="orders">
          <div class="orders-header">
            <h3>我的订单</h3>
          </div>
          <!-- 订单表格滚动容器 -->
          <div class="order-table-wrapper">
            <el-table :data="orderList" style="width: 100%">
              <el-table-column prop="oid" label="订单ID" width="120" />
              <el-table-column prop="price" label="总价格" width="100">
                <template #default="scope">
                  ¥{{ scope.row.price }}
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="100">
                <template #default="scope">
                  {{ getOrderStatusText(scope.row.status) }}
                </template>
              </el-table-column>
              <el-table-column label="创建时间" width="180">
                <template #default="scope">
                  {{ formatTime(scope.row.createTime) }}
                </template>
              </el-table-column>
              <el-table-column label="操作" width="150">
                <template #default="scope">
                  <el-button type="info" size="small" @click="viewOrderDetail(scope.row.oid)">
                    查看详情
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
          <div class="pagination-container" v-if="total > 0">
            <el-pagination
              v-model:current-page="currentPage"
              :page-size="pageSize"
              layout="prev, pager, next"
              :total="total"
              @current-change="handlePageChange"
            />
          </div>
        </el-tab-pane>
        <el-tab-pane label="我的收藏" name="favorites">
          <div class="favorites-header">
            <h3>我的收藏</h3>
          </div>
          <!-- 收藏列表滚动（已优化样式） -->
          <div class="favorite-table-wrapper">
            <el-table :data="favoritesList" style="width: 100%">
              <el-table-column prop="kind" label="类型" width="100">
                <template #default="scope">
                  {{ scope.row.kind === 1 ? '专辑' : '音乐' }}
                </template>
              </el-table-column>
              <el-table-column prop="name" label="名称" width="200" >
                <template #default="scope">
                  {{ scope.row.moaName }}
                </template>
              </el-table-column>
              <el-table-column label="歌手" width="150">
                <template #default="scope">
                  {{ scope.row.singer || '未知' }}
                </template>
              </el-table-column>
              <el-table-column label="收藏时间" width="180">
                <template #default="scope">
                  {{ formatTime(scope.row.createTime) }}
                </template>
              </el-table-column>
              <el-table-column label="操作" width="150">
                <template #default="scope">
                  <el-button type="danger" size="small" @click="removeFavorite(scope.row)">
                    取消收藏
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
          <div class="pagination-container" v-if="favoritesTotal > 0">
            <el-pagination
              v-model:current-page="favoritesPage"
              :page-size="favoritesPageSize"
              layout="prev, pager, next"
              :total="favoritesTotal"
              @current-change="handleFavoritesPageChange"
            />
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>
    <div v-else class="login-prompt">
      <p>请先登录</p>
      <el-button type="primary" @click="navigateTo('/login')">
        去登录
      </el-button>
    </div>

    <!-- 修改密码弹窗 -->
    <el-dialog
      v-model="changePasswordVisible"
      title="修改密码"
      width="500px"
    >
      <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef" label-width="80px">
        <el-form-item label="新密码" prop="password">
          <el-input v-model="passwordForm.password" type="password" placeholder="请输入新密码" />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="请确认新密码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="changePasswordVisible = false">取消</el-button>
          <el-button type="primary" @click="handleChangePassword">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 订单详情弹窗 -->
    <el-dialog
      v-model="orderDetailVisible"
      title="订单详情"
      width="80%"
    >
      <!-- 订单详情内容滚动容器 -->
      <div class="order-detail-content" v-if="currentOrder.oid">
        <p><strong>订单ID：</strong>{{ currentOrder.oid }}</p>
        <p><strong>创建时间：</strong>{{ formatTime(currentOrder.createTime) }}</p>
        <p><strong>总价格：</strong>¥{{ currentOrder.price }}</p>
        <p><strong>状态：</strong>{{ getOrderStatusText(currentOrder.status) }}</p>
        <h3>订单商品</h3>
        <el-table :data="orderItems" style="width: 100%">
          <el-table-column prop="name" label="商品名称" width="300" />
          <el-table-column prop="kind" label="商品类型" width="100">
            <template #default="scope">
              {{ scope.row.kind === 1 ? '专辑' : '音乐' }}
            </template>
          </el-table-column>
          <el-table-column prop="price" label="价格" width="100">
            <template #default="scope">
              ¥{{ scope.row.price }}
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getOrderList, getOrderDetail } from '../api/order'
import { changePassword } from '../api/auth'
import { collectionApi } from '../api'

const router = useRouter()
const isLoggedIn = ref(false)
const userInfo = ref({ username: '' })
const orderList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 标签页
const activeTab = ref('orders')

// 收藏列表
const favoritesList = ref([])
const favoritesPage = ref(1)
const favoritesPageSize = ref(10)
const favoritesTotal = ref(0)

// 修改密码
const changePasswordVisible = ref(false)
const passwordForm = ref({ password: '', confirmPassword: '' })
const passwordFormRef = ref()
const passwordRules = {
  password: [
    { required: true, message: '请输入新密码', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { 
      validator: (rule: any, value: string, callback: any) => {
        if (value !== passwordForm.value.password) {
          callback(new Error('两次输入密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

// 订单详情
const orderDetailVisible = ref(false)
const currentOrder = ref({})
const orderItems = ref([])

// 加载用户信息
const loadUserInfo = () => {
  const user = localStorage.getItem('user')
  if (user) {
    userInfo.value = JSON.parse(user)
    isLoggedIn.value = true
  }
}

// 加载订单列表
const loadOrderList = async () => {
  try {
    const params = {
      page: currentPage.value,
      pageSize: pageSize.value
    }

    const res = await getOrderList(params)
    if (res.code === 1) {
      orderList.value = res.data.rows || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('加载订单列表失败:', error)
  }
}

// 加载收藏列表
const loadFavoritesList = async () => {
  try {
    const response = await collectionApi.getCollectionList({
      page: favoritesPage.value,
      pageSize: favoritesPageSize.value,
      kind: 0 // 0表示查询所有类型的收藏，1表示专辑，2表示音乐
    })
    if (response.code === 1) {
      favoritesList.value = response.data.rows || []
      favoritesTotal.value = response.data.total || 0
    }
  } catch (error) {
    console.error('获取收藏列表失败:', error)
    ElMessage.error('获取收藏列表失败')
  }
}

// 取消收藏
const removeFavorite = async (item: any) => {
  try {
    await ElMessageBox.confirm(
      '确定要取消收藏吗？',
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    // 检查item对象的结构，确定正确的收藏ID字段
    console.log('取消收藏的item:', item)
    // 使用正确的收藏ID字段
    const collectionId = item.coId
    if (!collectionId) {
      ElMessage.error('收藏ID不存在')
      return
    }
    const response = await collectionApi.deleteCollection(collectionId)
    console.log('取消收藏响应:', response)
    if (response.code === 1) {
      ElMessage.success('取消收藏成功')
      loadFavoritesList()
    } else {
      ElMessage.error(response.msg || '取消收藏失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消收藏失败:', error)
      ElMessage.error('取消收藏失败')
    }
  }
}

// 处理收藏分页
const handleFavoritesPageChange = (page: number) => {
  favoritesPage.value = page
  loadFavoritesList()
}

// 分页处理
const handleSizeChange = (size: number) => {
  pageSize.value = size
  currentPage.value = 1
  loadOrderList()
}

const handlePageChange = (current: number) => {
  currentPage.value = current
  loadOrderList()
}

// 格式化时间
const formatTime = (time: any) => {
  if (!time) {
    return ''
  }
  
  // 如果是字符串，直接返回
  if (typeof time === 'string') {
    return time
  }
  
  // 如果是数组，转换为时间格式
  if (Array.isArray(time) && time.length === 6) {
    const [year, month, day, hour, minute, second] = time
    return `${year}-${String(month).padStart(2, '0')}-${String(day).padStart(2, '0')} ${String(hour).padStart(2, '0')}:${String(minute).padStart(2, '0')}:${String(second).padStart(2, '0')}`
  }
  
  // 如果是对象，尝试从对象中提取时间信息
  if (typeof time === 'object' && time !== null) {
    // 处理LocalDateTime类型的时间数据
    if (time.year && time.month && time.day && time.hour && time.minute && time.second) {
      return `${time.year}-${String(time.month).padStart(2, '0')}-${String(time.day).padStart(2, '0')} ${String(time.hour).padStart(2, '0')}:${String(time.minute).padStart(2, '0')}:${String(time.second).padStart(2, '0')}`
    }
    
    // 处理Date类型的时间数据
    if (time instanceof Date) {
      return time.toISOString().slice(0, 19).replace('T', ' ')
    }
  }
  
  return ''
}

// 获取订单状态文本
const getOrderStatusText = (status: number) => {
  switch (status) {
    case 1:
      return '已支付'
    case 2:
      return '已确认'
    case 3:
      return '已发货'
    case 4:
      return '已完成'
    case 5:
      return '已取消'
    case 6:
      return '退款'
    default:
      return '未知状态'
  }
}

// 查看订单详情
const viewOrderDetail = async (orderId: number) => {
  try {
    const res = await getOrderDetail(orderId)
    if (res.code === 1) {
      // 假设订单基本信息已经在orderList中，我们只需要获取商品列表
      // 找到对应的订单信息
      const orderInfo = orderList.value.find(item => item.oid === orderId)
      if (orderInfo) {
        currentOrder.value = orderInfo
      }
      // 后端返回的data直接是商品列表
      orderItems.value = res.data || []
      orderDetailVisible.value = true
    }
  } catch (error) {
    console.error('加载订单详情失败:', error)
  }
}

// 修改密码
const handleChangePassword = async () => {
  if (!passwordFormRef.value) return
  
  try {
    await passwordFormRef.value.validate()
    const res = await changePassword(passwordForm.value.password)
    if (res.code === 1) {
      ElMessage.success('密码修改成功')
      changePasswordVisible.value = false
      passwordForm.value = { password: '', confirmPassword: '' }
    }
  } catch (error) {
    console.error('修改密码失败:', error)
    ElMessage.error('修改密码失败')
  }
}

// 导航到指定页面
const navigateTo = (path: string) => {
  router.push(path)
}

// 初始化
onMounted(() => {
  loadUserInfo()
  if (isLoggedIn.value) {
    loadOrderList()
  }
})

// 监听activeTab变化，加载收藏列表
watch(activeTab, (newTab) => {
  if (newTab === 'favorites' && isLoggedIn.value) {
    loadFavoritesList()
  }
})
</script>

<style scoped>
/* 核心：个人中心主容器滚动（适配屏幕高度） */
.profile-container {
  padding: 20px 0;
  max-height: calc(100vh - 120px); /* 占满屏幕剩余高度 */
  overflow-y: auto; /* 垂直滚动条 */
  padding-right: 8px; /* 避免滚动条遮挡内容 */
}

.page-title {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 30px;
  color: var(--text-color);
}

.user-info-card,
.order-list-card {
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

.user-info {
  padding: 20px 0;
}

.user-info p {
  font-size: 16px;
  margin-bottom: 20px;
  color: var(--text-color);
}

/* 订单表格滚动容器 */
.order-table-wrapper {
  max-height: 450px;
  overflow-y: auto;
  margin-bottom: 20px;
}

/* 收藏表格滚动容器 */
.favorite-table-wrapper {
  max-height: 500px;
  overflow-y: auto;
  margin-bottom: 20px;
}

/* 订单详情弹窗内容滚动 */
.order-detail-content {
  max-height: 60vh;
  overflow-y: auto;
  padding-right: 10px;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.login-prompt {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 300px;
  background-color: var(--background-color);
  border: 1px solid var(--border-color);
  border-radius: 4px;
}

.login-prompt p {
  font-size: 18px;
  margin-bottom: 20px;
  color: var(--text-color);
}

/* 美化滚动条样式（全局生效） */
:deep(::-webkit-scrollbar) {
  width: 6px;
  height: 6px;
}
:deep(::-webkit-scrollbar-thumb) {
  background: #d1d5db;
  border-radius: 3px;
}
:deep(::-webkit-scrollbar-thumb:hover) {
  background: #9ca3af;
}
:deep(::-webkit-scrollbar-track) {
  background: #f9fafb;
}

@media screen and (max-width: 768px) {
  .profile-container {
    padding: 10px 0;
    max-height: calc(100vh - 80px);
  }
  
  .page-title {
    font-size: 20px;
    margin-bottom: 20px;
  }
  
  .user-info-card,
  .order-list-card {
    margin-bottom: 20px;
  }

  .profile-tabs {
    overflow-y: auto;         
    overflow-x: hidden;       
  }

  .order-table-wrapper,
  .favorite-table-wrapper {
    max-height: 350px;
  }
}
</style>