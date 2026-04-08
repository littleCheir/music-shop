import service from './index'

// 歌手列表查询
export const getArtistList = (params: {
  page?: number
  pageSize?: number
  singerId?: number
  sname?: string
  gender?: number
}) => {
  return service.get('/open/singer', { params })
}

// 歌手详情查看
export const getArtistDetail = (singerId: number) => {
  return service.get(`/open/singer/${singerId}`)
}
