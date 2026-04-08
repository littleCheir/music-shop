package example.musicserver.mapper;

import com.github.pagehelper.Page;
import example.musiccommen.constant.OperationType;
import example.musicpojo.dto.CollectionPageQueryDTO;
import example.musicpojo.dto.MusicPageQueryDTO;
import example.musicpojo.entity.Category;
import example.musicpojo.entity.Collection;
import example.musicpojo.entity.Music;
import example.musicpojo.entity.Singer;
import example.musicpojo.vo.MusicPageQueryVO;
import example.musicserver.annotation.AutoFill;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface MusicMapper {

    /**
     * 音乐分页查询
     * @param musicPageQueryDTO
     * @return
     */
    Page<MusicPageQueryVO> getMusicList(MusicPageQueryDTO musicPageQueryDTO);

    /**
     * 添加收藏
     * @param collection
     */
    @AutoFill(value = OperationType.INSERT)
    @Insert("insert into music_shop.collection (uid, kind, moa_id, create_time) " +
            "values (#{uid}, #{kind}, #{moaId}, #{createTime})")
    void addCollectMusic(Collection collection);

    /**
     * 收藏分页查询
     * @param collectionPageQueryDTO
     */
    Page<Collection> getCollectionList(CollectionPageQueryDTO collectionPageQueryDTO);

    /**
     * 根据歌手id查询
     * @param singerId
     */
    @Select("select * from music_shop.singer where singer_id = #{singerId}")
    Singer getSingerById(Long singerId);

    /**
     * 添加音乐
     * @param music
     */
    @AutoFill(value = OperationType.INSERT)
    @Insert("insert into music_shop.music (mname, singer_id, category_id, duration, play_count, price, create_time, update_time)" +
            "values (#{mname}, #{singerId}, #{categoryId}, #{duration}, #{playCount}, #{price}, #{createTime}, #{updateTime})")
    void addMusic(Music music);

    /**
     * 根据分类id查询
     * @param categoryId
     * @return
     */
    @Select("select * from music_shop.category where category_id = #{categoryId}")
    Category getCategoryById(Long categoryId);

    /**
     * 修改
     * @param music
     */
    @AutoFill(value = OperationType.UPDATE)
    void update(Music music);

    /**
     * 根据id查询音乐是否关联专辑
     * @param ids
     * @return
     */
    List<Integer> getMusicCountByMusicId(List<Long> ids);

    /**
     * 批量删除
     * @param ids
     */
    void delete(List<Long> ids);

    /**
     * 根据分类id查询音乐
     * @param cid
     * @return
     */
    @Select("select * from music_shop.music where category_id = #{cid}")
    List<Music> getMusicListByCid(Long cid);

    /**
     * 根据分类id查询音乐数量
     * @param cid
     * @return
     */
    @Select("select count(*) from music_shop.music where category_id = #{cid}")
    long getMusicCountByCategortId(Long cid);

    /**
     * 删除收藏
     * @param cid
     */
    @Delete("delete from music_shop.collection where coid = #{cid}")
    void deleteCollection(Long cid);

    /**
     * 根据id查询音乐
     * @param cid
     * @return
     */
    @Select("select * from music_shop.music where mid = #{cid}")
    Music getMusicById(Long cid);
}
