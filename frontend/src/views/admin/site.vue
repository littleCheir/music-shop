<template>
  <div class="site-management">
    <h2>网站信息管理</h2>
    <el-card class="site-card">
      <template #header>
        <div class="card-header">
          <span>网站基本信息</span>
          <el-button type="primary" @click="handleEdit">编辑</el-button>
        </div>
      </template>
      <div v-if="siteInfo" class="site-info">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="网站名称">{{ siteInfo.wname }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ siteInfo.phone }}</el-descriptions-item>
          <el-descriptions-item label="邮编">{{ siteInfo.postcode }}</el-descriptions-item>
          <el-descriptions-item label="网站ID">{{ siteInfo.wid }}</el-descriptions-item>
        </el-descriptions>
      </div>
      <div v-else class="loading">
        <el-skeleton :rows="5" animated />
      </div>
    </el-card>
    
    <!-- 编辑网站信息对话框 -->
    <el-dialog
      v-model="dialogVisible"
      title="编辑网站信息"
      width="50%"
    >
      <el-form :model="siteForm" label-width="80px">
        <el-form-item label="网站名称" prop="wname">
          <el-input v-model="siteForm.wname" placeholder="请输入网站名称" />
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="siteForm.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="邮编" prop="postcode">
          <el-input v-model="siteForm.postcode" placeholder="请输入邮编" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleUpdate">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { siteApi } from '../../api'

// 网站信息
const siteInfo = ref<any>(null)
// 对话框可见性
const dialogVisible = ref(false)
// 网站信息表单
const siteForm = ref({
  wid: '',
  wname: '',
  phone: '',
  postcode: ''
})

// 获取网站信息
const getSiteInfo = async () => {
  try {
    const response = await siteApi.getSiteInfo()
    if (response.code === 1) {
      siteInfo.value = response.data
    }
  } catch (error) {
    console.error('获取网站信息失败:', error)
  }
}

// 处理编辑
const handleEdit = () => {
  if (siteInfo.value) {
    siteForm.value = {
      wid: siteInfo.value.wid,
      wname: siteInfo.value.wname,
      phone: siteInfo.value.phone,
      postcode: siteInfo.value.postcode
    }
    dialogVisible.value = true
  }
}

// 处理更新
const handleUpdate = async () => {
  try {
    const response = await siteApi.updateSiteInfo(siteForm.value)
    if (response.code === 1) {
      ElMessage.success('网站信息更新成功')
      dialogVisible.value = false
      getSiteInfo()
    }
  } catch (error) {
    console.error('更新网站信息失败:', error)
  }
}

// 初始化
onMounted(() => {
  getSiteInfo()
})
</script>

<style scoped>
.site-management {
  padding: 20px;
}

.site-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.site-info {
  margin-top: 20px;
}

.loading {
  padding: 20px 0;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>