<template>
  <div class="order-management">
    <h2>订单管理</h2>
    <div class="search-bar">
      <el-input
        v-model="searchQuery"
        placeholder="搜索订单"
        style="width: 300px"
        prefix-icon="Search"
      />
      <el-button type="primary" @click="handleSearch">搜索</el-button>
    </div>
    <el-table
      :data="orderList"
      style="width: 100%"
      border
    >
      <el-table-column
        prop="oid"
        label="订单ID"
        width="120"
      />
      <el-table-column
        prop="uid"
        label="用户ID"
        width="120"
      />
      <el-table-column
        prop="price"
        label="总金额"
        width="120"
      />
      <el-table-column
        prop="status"
        label="状态"
        width="120"
      >
        <template #default="scope">
          <el-tag :type="getStatusType(scope.row.status)">
            {{ getStatusText(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column
        label="创建时间"
        width="180"
      >
        <template #default="scope">
          {{ formatTime(scope.row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column
        label="操作"
        width="200"
      >
        <template #default="scope">
          <el-button
            type="primary"
            size="small"
            @click="handleView(scope.row)"
            style="margin-right: 8px"
          >
            查看
          </el-button>
          <el-button
            type="success"
            size="small"
            @click="handleEdit(scope.row)"
          >
            修改状态
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="pagination">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>

    <!-- 查看订单详情弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      title="订单详情"
      width="600px"
    >
      <el-descriptions :column="2" border v-if="selectedOrder">
        <el-descriptions-item label="订单ID">{{ selectedOrder.oid }}</el-descriptions-item>
        <el-descriptions-item label="用户ID">{{ selectedOrder.uid }}</el-descriptions-item>
        <el-descriptions-item label="总金额">¥{{ selectedOrder.price }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(selectedOrder.status)">
            {{ getStatusText(selectedOrder.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间" :span="2">
          {{ formatTime(selectedOrder.createTime) }}
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 修改订单状态弹窗 -->
    <el-dialog
      v-model="statusDialogVisible"
      title="修改订单状态"
      width="400px"
    >
      <el-form :model="statusForm" label-width="100px">
        <el-form-item label="订单ID">
          <span>{{ statusForm.oid }}</span>
        </el-form-item>
        <el-form-item label="当前状态">
          <el-tag :type="getStatusType(selectedOrder?.status)">
            {{ getStatusText(selectedOrder?.status) }}
          </el-tag>
        </el-form-item>
        <el-form-item label="新状态">
          <el-select v-model="statusForm.status" placeholder="请选择新状态">
            <el-option label="已支付" :value="1" />
            <el-option label="已确认" :value="2" />
            <el-option label="已发货" :value="3" />
            <el-option label="已完成" :value="4" />
            <el-option label="已取消" :value="5" />
            <el-option label="退款" :value="6" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="statusDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleUpdateStatus">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { orderApi } from '../../api'

// 订单列表
const orderList = ref<any[]>([])
// 总条数
const total = ref(0)
// 当前页码
const currentPage = ref(1)
// 每页条数
const pageSize = ref(10)
// 搜索关键词
const searchQuery = ref('')
// 对话框可见性
const dialogVisible = ref(false)
const statusDialogVisible = ref(false)
// 选中的订单
const selectedOrder = ref<any>(null)
// 状态表单
const statusForm = ref({
  oid: '',
  status: ''
})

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
    // 处理 LocalDateTime 类型的时间数据
    if (time.year && time.month && time.day && time.hour && time.minute && time.second) {
      return `${time.year}-${String(time.month).padStart(2, '0')}-${String(time.day).padStart(2, '0')} ${String(time.hour).padStart(2, '0')}:${String(time.minute).padStart(2, '0')}:${String(time.second).padStart(2, '0')}`
    }
    
    // 处理 Date 类型的时间数据
    if (time instanceof Date) {
      return time.toISOString().slice(0, 19).replace('T', ' ')
    }
  }
  
  return ''
}

// 获取订单列表
const getOrderList = async () => {
  try {
    console.log('开始获取订单列表')
    const response = await orderApi.getAllOrders({
      page: currentPage.value,
      pageSize: pageSize.value
    })
    console.log('获取订单列表响应:', response)
    if (response.code === 1) {
      orderList.value = response.data.rows || []
      total.value = response.data.total || 0
      console.log('订单列表长度:', orderList.value.length)
      console.log('订单列表内容:', JSON.stringify(orderList.value))
    } else {
      console.log('获取订单列表失败:', response.message)
    }
  } catch (error) {
    console.error('获取订单列表失败:', error)
  }
}

// 处理搜索
const handleSearch = () => {
  currentPage.value = 1
  getOrderList()
}

// 处理分页大小变化
const handleSizeChange = (size: number) => {
  pageSize.value = size
  getOrderList()
}

// 处理页码变化
const handleCurrentChange = (current: number) => {
  currentPage.value = current
  getOrderList()
}

// 查看订单详情
const handleView = (order: any) => {
  selectedOrder.value = order
  dialogVisible.value = true
}

// 修改订单状态
const handleEdit = (order: any) => {
  selectedOrder.value = order
  statusForm.value = {
    oid: order.oid,
    status: order.status
  }
  statusDialogVisible.value = true
}

// 更新订单状态
const handleUpdateStatus = async () => {
  try {
    const response = await orderApi.updateOrderStatus({
      oid: statusForm.value.oid,
      status: statusForm.value.status
    })
    if (response.code === 1) {
      ElMessage.success('状态更新成功')
      statusDialogVisible.value = false
      getOrderList()
    }
  } catch (error) {
    console.error('更新订单状态失败:', error)
  }
}

// 获取状态类型
const getStatusType = (status: number) => {
  switch (status) {
    case 1: return 'info'      // 已支付
    case 2: return 'primary'   // 已确认
    case 3: return 'warning'   // 已发货
    case 4: return 'success'   // 已完成
    case 5: return 'danger'    // 已取消
    case 6: return 'info'      // 退款
    default: return 'default'
  }
}

// 获取状态文本
const getStatusText = (status: number) => {
  switch (status) {
    case 1: return '已支付'
    case 2: return '已确认'
    case 3: return '已发货'
    case 4: return '已完成'
    case 5: return '已取消'
    case 6: return '退款'
    default: return '未知状态'
  }
}

// 初始化
onMounted(() => {
  getOrderList()
})
</script>

<style scoped>
.order-management {
  padding: 20px;
}

.search-bar {
  margin-bottom: 20px;
  display: flex;
  gap: 10px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>