<template>
  <div class="cart-container">
    <h2 class="page-title">购物车</h2>
    
    <div v-if="isLoggedIn">
      <!-- 购物车列表 -->
      <el-table :data="cartList" style="width: 100%; max-height: 500px; overflow-y: auto;">
        <el-table-column type="selection" width="55" />
        <el-table-column prop="name" label="商品名称" width="300" />
        <el-table-column prop="kind" label="商品类型" width="100">
          <template #default="scope">
            {{ scope.row.kind === 1 ? '专辑' : '音乐' }}
          </template>
        </el-table-column>
        <el-table-column prop="price" label="价格" width="100" />
        <el-table-column label="操作" width="150">
          <template #default="scope">
            <el-button type="danger" size="small" @click="handleDeleteCartItem(scope.row.spid)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 操作栏 -->
      <div class="cart-actions">
        <el-button type="danger" @click="handleClearCart">
          清空购物车
        </el-button>
        <div class="total-section">
          <span class="total-text">总计：</span>
          <span class="total-price">¥{{ totalPrice }}</span>
          <el-button type="primary" @click="handleCreateOrder">
            结算
          </el-button>
        </div>
      </div>
    </div>
    <div v-else class="login-prompt">
      <p>请先登录</p>
      <el-button type="primary" @click="navigateTo('/login')">
        去登录
      </el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getCartList, deleteCartItem, clearCart } from '../api/cart'
import { createOrder } from '../api/order'

const router = useRouter()
const cartList = ref([])
const isLoggedIn = ref(false)

// 计算总价格
const totalPrice = computed(() => {
  return cartList.value.reduce((sum, item) => {
    // 确保item.price存在且是数字
    return sum + (Number(item.price) || 0)
  }, 0)
})

// 加载购物车列表
const loadCartList = async () => {
  try {
    const res = await getCartList()
    console.log('购物车列表响应:', res)
    if (res.code === 1) {
      // 根据后端返回的数据结构，购物车列表在res.data.rows中
      cartList.value = res.data?.rows || []
    }
  } catch (error) {
    console.error('加载购物车失败:', error)
  }
}

// 删除购物车商品
const handleDeleteCartItem = async (spid: number) => {
  try {
    const res = await deleteCartItem([spid])
    if (res.code === 1) {
      ElMessage.success('删除成功')
      loadCartList()
    }
  } catch (error) {
    console.error('删除失败:', error)
    ElMessage.error('删除失败')
  }
}

// 清空购物车
const handleClearCart = async () => {
  try {
    const res = await clearCart()
    if (res.code === 1) {
      ElMessage.success('清空购物车成功')
      loadCartList()
    }
  } catch (error) {
    console.error('清空购物车失败:', error)
    ElMessage.error('清空购物车失败')
  }
}

// 创建订单
const handleCreateOrder = async () => {
  try {
    if (cartList.value.length === 0) {
      ElMessage.warning('购物车为空')
      return
    }

    const res = await createOrder()
    if (res.code === 1) {
      ElMessage.success('订单创建成功')
      // 清空购物车
      await clearCart()
      // 跳转到订单列表
      router.push('/profile')
    }
  } catch (error) {
    console.error('创建订单失败:', error)
    ElMessage.error('创建订单失败')
  }
}

// 导航到指定页面
const navigateTo = (path: string) => {
  router.push(path)
}

// 初始化
onMounted(() => {
  // 检查登录状态
  const user = localStorage.getItem('user')
  if (user) {
    isLoggedIn.value = true
    loadCartList()
  }
})
</script>

<style scoped>
.cart-container {
  padding: 20px 0;
}

.page-title {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 30px;
  color: var(--text-color);
}

.cart-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 20px;
  padding: 20px;
  background-color: var(--background-color);
  border: 1px solid var(--border-color);
  border-radius: 4px;
}

.total-section {
  display: flex;
  align-items: center;
  gap: 10px;
}

.total-text {
  font-size: 16px;
  font-weight: bold;
}

.total-price {
  font-size: 20px;
  font-weight: bold;
  color: var(--danger-color);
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
  .cart-container {
    padding: 10px 0;
  }
  
  .page-title {
    font-size: 20px;
    margin-bottom: 20px;
  }
  
  .cart-actions {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .total-section {
    width: 100%;
    justify-content: space-between;
  }
}
</style>
