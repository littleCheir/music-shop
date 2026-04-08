package example.musicserver.server;

import example.musiccommen.result.PageResult;
import example.musicpojo.dto.CollectionPageQueryDTO;
import example.musicpojo.dto.MusicPageQueryDTO;
import example.musicpojo.entity.Collection;
import example.musicpojo.entity.Music;

import java.util.List;

public interface MusicService {

    /**
     * 音乐分页查询
     * @param musicPageQueryDTO
     * @return
     */
    Object getMusicList(MusicPageQueryDTO musicPageQueryDTO);

    /**
     *  添加收藏
     * @param collection
     */
    void addCollectMusic(Collection collection);

    /**
     * 收藏分页查询
     *
     * @param collectionPageQueryDTO
     * @return
     */
    PageResult getCollectionList(CollectionPageQueryDTO collectionPageQueryDTO);

    /**
     * 添加音乐
     * @param music
     */
    void addMusic(Music music);

    /**
     * 修改音乐
     * @param music
     */
    void updateMusic(Music music);

    /**
     * 删除音乐
     * @param ids
     */
    void deleteMusic(List<Long> ids);

    /**
     * 根据分类id查询音乐
     * @param cid
     * @return
     */
    PageResult getMusicListByCid(Long cid);

    /**
     * 删除收藏
     * @param cid
     */
    void deleteCollection(Long cid);

    /**
     * 根据id查询音乐
     * @param cid
     * @return
     */
    Music getMusicById(Long cid);
}
