import service from './index'

// 添加商品到购物车
export const addToCart = (data: {
  uid: number
  kind: number
  moaId: number
  price: number
}) => {
  return service.post('/shoppingCart', { shoppingCart: data })
}

// 查看购物车列表
export const getCartList = () => {
  return service.get('/shoppingCart')
}

// 删除购物车商品
export const deleteCartItem = (spid: number[]) => {
  return service.delete('/shoppingCart', { params: { spid } })
}

// 清空购物车
export const clearCart = () => {
  return service.delete('/shoppingCart/clear')
}
