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

      <!-- 订单列表 -->
      <el-card class="order-list-card">
        <template #header>
          <div class="card-header">
            <h3>订单列表</h3>
          </div>
        </template>
        <el-table :data="orderList" style="width: 100%">
          <el-table-column prop="orderId" label="订单ID" width="180" />
          <el-table-column prop="createTime" label="创建时间" width="200" />
          <el-table-column prop="totalPrice" label="总价格" width="100" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="scope">
              {{ getOrderStatusText(scope.row.status) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150">
            <template #default="scope">
              <el-button type="info" size="small" @click="viewOrderDetail(scope.row.orderId)">
                查看详情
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
      <div v-if="currentOrder.orderId">
        <p><strong>订单ID：</strong>{{ currentOrder.orderId }}</p>
        <p><strong>创建时间：</strong>{{ currentOrder.createTime }}</p>
        <p><strong>总价格：</strong>¥{{ currentOrder.totalPrice }}</p>
        <p><strong>状态：</strong>{{ getOrderStatusText(currentOrder.status) }}</p>
        <h3>订单商品</h3>
        <el-table :data="orderItems" style="width: 100%">
          <el-table-column prop="name" label="商品名称" width="300" />
          <el-table-column prop="kind" label="商品类型" width="100">
            <template #default="scope">
              {{ scope.row.kind === 1 ? '音乐' : '专辑' }}
            </template>
          </el-table-column>
          <el-table-column prop="price" label="价格" width="100" />
        </el-table>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getOrderList, getOrderDetail } from '../api/order'
import { changePassword } from '../api/auth'

const router = useRouter()
const isLoggedIn = ref(false)
const userInfo = ref({ username: '' })
const orderList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 修改密码
const changePasswordVisible = ref(false)
const passwordForm = ref({ password: '', confirmPassword: '' })
const passwordFormRef = ref()
const passwordRules = {
  password: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少6位', trigger: 'blur' }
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

// 分页处理
const handleSizeChange = (size: number) => {
  pageSize.value = size
  currentPage.value = 1
  loadOrderList()
}

const handleCurrentChange = (current: number) => {
  currentPage.value = current
  loadOrderList()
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
      currentOrder.value = res.data
      orderItems.value = res.data.items || []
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
</script>

<style scoped>
.profile-container {
  padding: 20px 0;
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

.pagination-section {
  display: flex;
  justify-content: center;
  margin-top: 30px;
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

@media screen and (max-width: 768px) {
  .profile-container {
    padding: 10px 0;
  }
  
  .page-title {
    font-size: 20px;
    margin-bottom: 20px;
  }
  
  .user-info-card,
  .order-list-card {
    margin-bottom: 20px;
  }
}
</style>
