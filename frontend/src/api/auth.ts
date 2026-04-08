import service from './index'

// 登录接口
export const login = (data: { username: string; password: string }) => {
  return service.post('/login', { user: data })
}

// 注册接口
export const register = (data: { username: string; password: string; phone?: string; gender?: number }) => {
  return service.post('/open/user', { user: data })
}

// 修改密码接口
export const changePassword = (password: string) => {
  return service.post('/user/pas', { password })
}
