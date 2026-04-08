package example.musicserver.server;

import example.musiccommen.result.PageResult;
import example.musicpojo.dto.AlbumAddDTO;
import example.musicpojo.dto.AlbumPageQueryDTO;
import example.musicpojo.entity.Album;
import example.musicpojo.entity.Music;
import example.musicpojo.vo.AlbumMusicDetailVO;

import java.util.List;

public interface AlbumService {

    /**
     * 专辑分页查询
     * @return
     */
    PageResult getAlbumList(AlbumPageQueryDTO albumPageQueryDTO);

    /**
     * 添加专辑
     */
    void addAlbum(AlbumAddDTO albumAddDTO);

    /**
     * 修改专辑
     */
    void updateAlbum(AlbumAddDTO albumAddDTO);

    /**
     * 删除专辑
     */
    void deleteAlbum(Long albumId);

    /**
     * 专辑下辖的音乐
     */
    List<AlbumMusicDetailVO> getAlbumMusic(Long albumId);

    /**
     * 根据id查询专辑
     */
    Album getAlbumById(Long aid);
}
