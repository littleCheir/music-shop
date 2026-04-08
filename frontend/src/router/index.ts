import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    name: 'Home',
    component: () => import('../views/Home.vue')
  },
  {
    path: '/album',
    name: 'Album',
    component: () => import('../views/Album.vue')
  },
  {
    path: '/music',
    name: 'Music',
    component: () => import('../views/Music.vue')
  },
  {
    path: '/artist',
    name: 'Artist',
    component: () => import('../views/Artist.vue')
  },
  {
    path: '/cart',
    name: 'Cart',
    component: () => import('../views/Cart.vue')
  },
  {
    path: '/category',
    name: 'Category',
    component: () => import('../views/Category.vue')
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('../views/Profile.vue')
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  // 管理员页面路由
  {
    path: '/admin/users',
    name: 'AdminUsers',
    component: () => import('../views/admin/users.vue')
  },
  {
    path: '/admin/music',
    name: 'AdminMusic',
    component: () => import('../views/admin/music.vue')
  },
  {
    path: '/admin/album',
    name: 'AdminAlbum',
    component: () => import('../views/admin/album.vue')
  },
  {
    path: '/admin/artist',
    name: 'AdminArtist',
    component: () => import('../views/admin/artist.vue')
  },
  {
    path: '/admin/category',
    name: 'AdminCategory',
    component: () => import('../views/admin/category.vue')
  },
  {
    path: '/admin/orders',
    name: 'AdminOrders',
    component: () => import('../views/admin/orders.vue')
  },
  {
    path: '/admin/site',
    name: 'AdminSite',
    component: () => import('../views/admin/site.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
