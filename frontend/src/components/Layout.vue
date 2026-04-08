<template>
  <el-container class="layout-container">
    <!-- 顶部导航栏 -->
    <el-header height="60px" class="header">
      <div class="header-left">
        <h1 class="logo">音乐商城</h1>
      </div>
      <div class="header-right">
        <el-button 
          type="text" 
          @click="toggleTheme"
          :icon="isDark ? 'Sunny' : 'Moon'"
        >
          {{ isDark ? '切换到浅色模式' : '切换到深色模式' }}
        </el-button>
        <el-button 
          type="primary" 
          v-if="!isLoggedIn" 
          @click="navigateTo('/login')"
        >
          登录/注册
        </el-button>
        <el-dropdown v-else>
          <span class="user-info">
            {{ username }} ({{ userRole === 1 ? '管理员' : '普通用户' }})
            <el-icon class="el-icon--right"><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item @click="navigateTo('/profile')">个人中心</el-dropdown-item>
              <el-dropdown-item @click="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </el-header>
    
    <!-- 滚动进度条 -->
    <div class="progress-bar" :style="{ width: progress + '%' }"></div>
    
    <el-container>
      <!-- 左侧菜单栏 -->
      <el-aside width="200px" class="sidebar">
        <el-menu
          :default-active="activeMenu"
          class="menu"
          router
        >
          <el-menu-item index="/">
            <el-icon><House /></el-icon>
            <span>首页</span>
          </el-menu-item>
          <el-menu-item index="/album">
            <el-icon><CollectionTag /></el-icon>
            <span>专辑</span>
          </el-menu-item>
          <el-menu-item index="/music">
            <el-icon><Headset /></el-icon>
            <span>音乐</span>
          </el-menu-item>
          <el-menu-item index="/artist">
            <el-icon><User /></el-icon>
            <span>歌手</span>
          </el-menu-item>
          <el-menu-item index="/cart">
            <el-icon><ShoppingCart /></el-icon>
            <span>购物车</span>
          </el-menu-item>
          <el-menu-item index="/category">
            <el-icon><Grid /></el-icon>
            <span>分类</span>
          </el-menu-item>
          <el-menu-item index="/profile">
            <el-icon><UserFilled /></el-icon>
            <span>个人中心</span>
          </el-menu-item>
          <!-- 管理员菜单 -->
          <el-sub-menu v-if="userRole === 1" index="/admin">
            <template #title>
              <el-icon><Setting /></el-icon>
              <span>管理中心</span>
            </template>
            <el-menu-item index="/admin/users">
              <span>用户管理</span>
            </el-menu-item>
            <el-menu-item index="/admin/music">
              <span>音乐管理</span>
            </el-menu-item>
            <el-menu-item index="/admin/album">
              <span>专辑管理</span>
            </el-menu-item>
            <el-menu-item index="/admin/artist">
              <span>歌手管理</span>
            </el-menu-item>
            <el-menu-item index="/admin/category">
              <span>分类管理</span>
            </el-menu-item>
            <el-menu-item index="/admin/orders">
              <span>订单管理</span>
            </el-menu-item>
            <el-menu-item index="/admin/site">
              <span>网站信息管理</span>
            </el-menu-item>
          </el-sub-menu>
        </el-menu>
      </el-aside>
      
      <!-- 主内容区域 -->
      <el-main class="main-content">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { House, CollectionTag, Headset, User, ShoppingCart, Grid, UserFilled, Moon, Sunny, ArrowDown, Setting } from '@element-plus/icons-vue'
import tokenManager from '../utils/tokenManager'

const router = useRouter()
const route = useRoute()

// 主题切换
const isDark = ref(false)

// 登录状态
const isLoggedIn = ref(false)
const username = ref('')
const userRole = ref(0) // 0表示普通用户，1表示管理员

// 滚动进度
const progress = ref(0)

// 激活的菜单
const activeMenu = computed(() => {
  return route.path
})

// 导航到指定页面
const navigateTo = (path: string) => {
  router.push(path)
}

// 切换主题
const toggleTheme = () => {
  isDark.value = !isDark.value
  if (isDark.value) {
    document.body.classList.add('dark-theme')
    localStorage.setItem('theme', 'dark')
  } else {
    document.body.classList.remove('dark-theme')
    localStorage.setItem('theme', 'light')
  }
}

// 退出登录
const logout = () => {
  tokenManager.clearToken()
  tokenManager.clearUser()
  isLoggedIn.value = false
  username.value = ''
  userRole.value = 0
  router.push('/login')
}

// 计算滚动进度
const handleScroll = (event: Event) => {
  const target = event.target as HTMLElement
  const scrollTop = target.scrollTop
  const scrollHeight = target.scrollHeight
  const clientHeight = target.clientHeight
  const scrollPercentage = (scrollTop / (scrollHeight - clientHeight)) * 100
  progress.value = Math.min(scrollPercentage, 100)
}

// 监听用户信息变化
const user = tokenManager.getReactiveUser()
watch(user, (newUser) => {
  if (newUser) {
    isLoggedIn.value = true
    username.value = newUser.username
    userRole.value = newUser.role || 0
  } else {
    isLoggedIn.value = false
    username.value = ''
    userRole.value = 0
  }
}, { immediate: true })

// 初始化
onMounted(() => {
  // 恢复主题设置
  const savedTheme = localStorage.getItem('theme')
  if (savedTheme === 'dark') {
    isDark.value = true
    document.body.classList.add('dark-theme')
  }
  
  // 添加滚动事件监听器到main-content元素
  const addScrollListener = () => {
    const mainContent = document.querySelector('.main-content')
    if (mainContent) {
      // 先移除可能存在的监听器，避免重复添加
      mainContent.removeEventListener('scroll', handleScroll)
      // 添加新的监听器
      mainContent.addEventListener('scroll', handleScroll)
    }
  }
  
  // 初始添加
  addScrollListener()
  
  // 监听路由变化，确保每次路由切换后都重新添加监听器
  router.afterEach(() => {
    // 延迟执行，确保DOM已经更新
    setTimeout(addScrollListener, 100)
  })
})

// 清理
onUnmounted(() => {
  // 移除滚动事件监听器
  const mainContent = document.querySelector('.main-content')
  if (mainContent) {
    mainContent.removeEventListener('scroll', handleScroll)
  }
})
</script>

<style scoped>
.layout-container {
  height: 100vh;
  overflow: hidden;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.logo {
  font-size: 20px;
  font-weight: bold;
  margin: 0;
  color: var(--primary-color);
}

.header-right {
  display: flex;
  align-items: center;
  gap: 10px;
}

.user-info {
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 5px;
}

/* 滚动进度条 */
.progress-bar {
  height: 3px;
  background-color: var(--primary-color);
  position: fixed;
  top: 60px;
  left: 0;
  z-index: 9999;
  transition: width 0.1s ease;
}

.sidebar {
  height: calc(100vh - 60px);
  overflow-y: auto;
}

.menu {
  height: 100%;
}

.main-content {
  overflow-y: auto;
  padding: 20px;
}

/* 过渡动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

/* 响应式设计 */
@media screen and (max-width: 768px) {
  .header {
    padding: 0 10px;
  }
  
  .logo {
    font-size: 16px;
  }
  
  .sidebar {
    height: auto;
  }
  
  .main-content {
    padding: 10px;
  }
  
  .progress-bar {
    top: 56px;
  }
}
</style>
