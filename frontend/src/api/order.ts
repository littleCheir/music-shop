import service from './index'

// 创建订单
export const createOrder = () => {
  return service.post('/order/addOrder')
}

// 查看订单列表
export const getOrderList = (params: {
  page?: number
  pageSize?: number
}) => {
  return service.get('/order', { params })
}

// 查看订单详情
export const getOrderDetail = (oid: number) => {
  return service.get(`/order/${oid}`)
}

// 修改订单状态
export const updateOrderStatus = (oid: number, status: number) => {
  return service.put('/order', { oid, status })
}
