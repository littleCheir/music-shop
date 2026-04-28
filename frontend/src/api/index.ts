import axios from 'axios'
import tokenManager from '../utils/tokenManager'

// 创建axios实例
const service = axios.create({
  baseURL: 'http://localhost:8080',
  timeout: 10000
})

// 请求拦截器
service.interceptors.request.use(
  config => {
    // 从内存中获取token
    const token = tokenManager.getToken()
    if (token) {
      config.headers.token = token
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  response => {
    const data = response.data
    // 处理未登录错误
    if (data.code === 0 && data.msg === '未登录') {
      // 清除token
      tokenManager.clearToken()
      tokenManager.clearUser()
      // 跳转到登录页
      window.location.href = '/login'
    }
    return data
  },
  error => {
    // 处理401错误
    if (error.response && error.response.status === 401) {
      // 清除token
      tokenManager.clearToken()
      tokenManager.clearUser()
      // 跳转到登录页
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

// 订单相关API
export const orderApi = {
  // 获取所有订单
  getAllOrders: (params: { page: number; pageSize: number }) => {
    return service.get('/order/all', { params })
  },
  // 更新订单状态
  updateOrderStatus: (params: { oid: string; status: number }) => {
    return service.put('/order', {}, { params })
  },
  // 获取订单详情
  getOrderDetail: (oid: string) => {
    return service.get(`/order/${oid}`)
  }
}

// 网站信息相关API
export const siteApi = {
  // 获取网站信息
  getSiteInfo: () => {
    return service.get('/open/web')
  },
  // 更新网站信息
  updateSiteInfo: (data: { wid: string; wname: string; phone: string; postcode: string }) => {
    return service.put('/web', data)
  }
}

// 用户相关API
export const userApi = {
  // 获取用户列表
  getUserList: (params: any) => {
    return service.get('/user/page', { params })
  },
  // 添加用户
  addUser: (data: any) => {
    return service.post('/user', data)
  },
  // 更新用户
  updateUser: (data: any) => {
    return service.put('/user', data)
  },
  // 删除用户
  deleteUser: (ids: string[]) => {
    return service.delete('/user', { params: { ids } })
  },
  // 修改用户状态或角色
  updateUserStatusOrRole: (data: any) => {
    return service.post('/user/statusOrRole', data)
  }
}

// 音乐相关API
export const musicApi = {
  // 获取音乐列表
  getMusicList: (params: any) => {
    return service.get('/open/music', { params })
  },
  // 添加音乐
  addMusic: (data: any) => {
    return service.post('/music', data)
  },
  // 更新音乐
  updateMusic: (data: any) => {
    return service.put('/music', data)
  },
  // 删除音乐
  deleteMusic: (ids: string[]) => {
    return service.delete('/music', { params: { ids } })
  }
}

// 专辑相关API
export const albumApi = {
  // 获取专辑列表
  getAlbumList: (params: any) => {
    return service.get('/open/album', { params })
  },
  // 添加专辑
  addAlbum: (data: any) => {
    return service.post('/album', data)
  },
  // 更新专辑
  updateAlbum: (data: any) => {
    return service.put('/album', data)
  },
  // 删除专辑
  deleteAlbum: (albumId: string) => {
    return service.delete(`/album/${albumId}`)
  }
}

// 歌手相关API
export const singerApi = {
  // 获取歌手列表
  getSingerList: (params: any) => {
    return service.get('/open/singer', { params })
  },
  // 添加歌手
  addSinger: (data: any) => {
    return service.post('/singer', data)
  },
  // 更新歌手
  updateSinger: (data: any) => {
    return service.put('/singer', data)
  },
  // 删除歌手
  deleteSinger: (ids: string[]) => {
    return service.delete('/singer', { params: { ids } })
  }
}

// 分类相关API
export const categoryApi = {
  // 获取分类列表
  getCategoryList: () => {
    return service.get('/open/category')
  },
  // 添加分类
  addCategory: (data: any) => {
    return service.post('/category', data)
  },
  // 更新分类
  updateCategory: (data: any) => {
    return service.put('/category', data)
  },
  // 删除分类
  deleteCategory: (ids: string[]) => {
    return service.delete('/category', { params: { ids } })
  }
}

// 收藏相关API
export const collectionApi = {
  // 获取收藏列表
  getCollectionList: (data: any) => {
    return service.post('/music/collection/page', data)
  },
  // 添加收藏
  addCollection: (data: any) => {
    return service.post('/music/collection', data)
  },
  // 删除收藏
  deleteCollection: (cid: number) => {
    return service.delete('/music/collection', { params: { cid } })
  }
}

// 购物车相关API
export const cartApi = {
  // 获取购物车列表
  getCartList: () => {
    return service.get('/shoppingCart')
  },
  // 添加到购物车
  addToCart: (data: any) => {
    return service.post('/shoppingCart', data)
  },
  // 清空购物车
  clearCart: () => {
    return service.delete('/shoppingCart/clear')
  }
}

export default service
