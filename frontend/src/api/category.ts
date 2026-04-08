import service from './index'

// 分类列表查询
export const getCategoryList = () => {
  return service.get('/open/category')
}

// 按分类查看音乐
export const getMusicByCategory = (categoryId: number, params: {
  page?: number
  pageSize?: number
}) => {
  return service.get('/open/music', { params: { ...params, categoryId } })
}
