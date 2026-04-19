<template>
  <div class="login-container">
    <el-card class="login-card">
      <template #header>
        <div class="login-header">
          <h2>登录/注册</h2>
        </div>
      </template>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="loading">
            {{ loading ? '处理中...' : '登录/注册' }}
          </el-button>
        </el-form-item>
        <el-form-item v-if="message" :class="messageType">
          {{ message }}
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { login, register } from '../api/auth'
import tokenManager from '../utils/tokenManager'

const router = useRouter()
const formRef = ref()
const loading = ref(false)
const message = ref('')
const messageType = ref('success-message')

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    loading.value = true
    
    // 先尝试登录
    console.log('登录请求开始', form)
    const loginRes = await login(form)
    console.log('登录请求结果', loginRes)
    
    if (loginRes.code === 1) {
      // 登录成功
      console.log('登录成功', loginRes.data)
      tokenManager.setToken(loginRes.data.token)
      tokenManager.setUser({ 
        username: form.username, 
        role: loginRes.data.role,
        uid: loginRes.data.uid
      })
      message.value = '登录成功'
      messageType.value = 'success-message'
      setTimeout(() => {
        router.push('/')
      }, 1000)
    } else {
      // 登录失败，尝试注册
      console.log('登录失败，尝试注册')
      const registerRes = await register(form)
      console.log('注册请求结果', registerRes)
      if (registerRes.code === 1) {
        // 注册成功后自动登录
        console.log('注册成功，自动登录')
        const loginAgainRes = await login(form)
        console.log('自动登录结果', loginAgainRes)
        if (loginAgainRes.code === 1) {
          tokenManager.setToken(loginAgainRes.data.token)
          tokenManager.setUser({ 
            username: form.username, 
            role: loginAgainRes.data.role,
            uid: loginAgainRes.data.uid
          })
          message.value = '注册并登录成功'
          messageType.value = 'success-message'
          setTimeout(() => {
            router.push('/')
          }, 1000)
        }
      } else {
        message.value = '注册失败，请重试'
        messageType.value = 'error-message'
      }
    }
  } catch (error) {
    console.error('登录失败', error)
    message.value = '操作失败，请重试'
    messageType.value = 'error-message'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background-color: var(--content-bg);
  padding: 20px;
}

.login-card {
  width: 100%;
  max-width: 400px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.login-header {
  display: flex;
  justify-content: center;
}

.success-message {
  color: var(--secondary-color);
  text-align: center;
}

.error-message {
  color: var(--danger-color);
  text-align: center;
}

@media screen and (max-width: 768px) {
  .login-card {
    max-width: 100%;
  }
}
</style>
