import service from './index'

// 专辑列表查询
export const getAlbumList = (params: {
  page?: number
  pageSize?: number
  albumId?: number
  aname?: string
  singerId?: number
  startTime?: string
  endTime?: string
}) => {
  return service.get('/open/album', { params })
}

// 专辑详情查看
export const getAlbumDetail = (albumId: number) => {
  return service.get(`/open/album/${albumId}`)
}

// 专辑下辖歌曲查询
export const getAlbumMusicList = (albumId: number) => {
  return service.get('/open/album/music', { params: { albumId } })
}
