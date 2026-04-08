import service from './index'

// 网站基本信息展示
export const getWebInfo = () => {
  return service.get('/open/web')
}

// 更新网站信息
export const updateWebInfo = (data: {
  wname: string
  phone: string
  postcode: string
}) => {
  return service.put('/web', { web: data })
}
