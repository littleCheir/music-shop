import service from './index'

// 音乐列表查询
export const getMusicList = (params: {
  page?: number
  pageSize?: number
  mname?: string
  singerId?: number
  albumId?: number
  categoryId?: number
}) => {
  return service.get('/open/music', { params })
}

// 音乐详情查看
export const getMusicDetail = (mid: number) => {
  return service.get(`/open/music/${mid}`)
}

// 添加音乐到收藏夹
export const addMusicToCollection = (data: {
  uid: number
  kind: number
  moaId: number
}) => {
  return service.post('/music/collection', { collection: data })
}

// 收藏列表管理
export const getCollectionList = (params: {
  page?: number
  pageSize?: number
  uid?: number
  kind?: number
  moaId?: number
  startTime?: string
  endTime?: string
}) => {
  return service.get('/music/collection/page', { params })
}
