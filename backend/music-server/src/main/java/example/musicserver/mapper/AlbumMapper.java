package example.musicserver.mapper;

import com.github.pagehelper.Page;
import example.musiccommen.constant.OperationType;
import example.musiccommen.result.PageResult;
import example.musicpojo.dto.AlbumPageQueryDTO;
import example.musicpojo.entity.Album;
import example.musicpojo.entity.AlbumMusic;
import example.musicpojo.entity.Music;
import example.musicpojo.vo.AlbumMusicDetailVO;
import example.musicpojo.vo.AlbumPageQueryVO;
import example.musicserver.annotation.AutoFill;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface AlbumMapper {

    /**
     * 专辑分页查询
     * @param albumPageQueryDTO
     * @return
     */
    Page<AlbumPageQueryVO> getAlbumList(AlbumPageQueryDTO albumPageQueryDTO);

    /**
     * 添加专辑
     * @param album
     */
    @AutoFill(value = OperationType.INSERT)
    @Insert("insert into music_shop.album (aname, singer_id, create_time, update_time, price) " +
            "values (#{aname}, #{singerId}, #{createTime}, #{updateTime}, #{price})")
    @Options(useGeneratedKeys = true, keyProperty = "albumId")
    void addAlbum(Album album);

    /**
     * 添加专辑下辖的音乐
     * @param musicList
     */
    void addAlbumMusic(List<AlbumMusic> musicList);

    /**
     * 修改专辑
     * @param album
     */
    @AutoFill(value = OperationType.UPDATE)
    void updateAlbum(Album album);

    /**
     * 删除专辑下辖的音乐
     * @param albumId
     */
    @Delete("delete from music_shop.album_music where album_id = #{albumId}")
    void deleteAlbumMusic(Long albumId);

    /**
     * 删除专辑
     * @param albumId
     */
    @Delete("delete from music_shop.album where album_id = #{albumId}")
    void deleteAlbum(Long albumId);

    /**
     * 专辑下辖的音乐
     * @param albumId
     * @return
     */
    List<AlbumMusicDetailVO> getAlbumMusic(Long albumId);

    /**
     * 根据id查询专辑
     * @param aid
     * @return
     */
    @Select("select * from music_shop.album where album_id = #{aid}")
    Album getAlbumById(Long aid);
}
