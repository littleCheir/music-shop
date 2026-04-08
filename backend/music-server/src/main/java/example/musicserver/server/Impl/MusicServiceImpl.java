package example.musicserver.server.Impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import example.musiccommen.constant.MessageConstant;
import example.musiccommen.context.ThreadLocalContext;
import example.musiccommen.exception.BaseException;
import example.musicpojo.dto.CollectionPageQueryDTO;
import example.musicpojo.dto.MusicPageQueryDTO;
import example.musicpojo.entity.Category;
import example.musicpojo.entity.Collection;
import example.musicpojo.entity.Music;
import example.musicpojo.entity.Singer;
import example.musicpojo.vo.MusicPageQueryVO;
import example.musicserver.mapper.MusicMapper;
import example.musicserver.server.MusicService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import example.musiccommen.result.PageResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MusicServiceImpl implements MusicService {

    @Autowired
    private MusicMapper musicMapper;

    /**
     * 音乐分页查询
     * @param musicPageQueryDTO
     * @return
     */
    @Override
    public PageResult getMusicList(MusicPageQueryDTO musicPageQueryDTO) {
        int pageNum = musicPageQueryDTO.getPage() != null ? musicPageQueryDTO.getPage() : 1;
        int pageSize = musicPageQueryDTO.getPageSize() != null ? musicPageQueryDTO.getPageSize() : 10;
        PageHelper.startPage(pageNum, pageSize);

        Page<MusicPageQueryVO> page = musicMapper.getMusicList(musicPageQueryDTO);

        return new PageResult(page.getTotal(), page.getResult());

    }

    /**
     * 添加收藏的音乐
     * @param collection
     */
    @Override
    public void addCollectMusic(Collection collection) {
        musicMapper.addCollectMusic(collection);
    }

    /**
     * 收藏分页查询
     *
     * @param collectionPageQueryDTO
     * @return
     */
    @Override
    public PageResult getCollectionList(CollectionPageQueryDTO collectionPageQueryDTO) {
        int pageNum = collectionPageQueryDTO.getPage() != null ? collectionPageQueryDTO.getPage() : 1;
        int pageSize = collectionPageQueryDTO.getPageSize() != null ? collectionPageQueryDTO.getPageSize() : 10;
        PageHelper.startPage(pageNum, pageSize);
        collectionPageQueryDTO.setUid(ThreadLocalContext.getCurrentId());

        Page<Collection> page = musicMapper.getCollectionList(collectionPageQueryDTO);
        return new PageResult(page.getTotal(), page.getResult());
    }

    /**
     * 添加音乐
     * @param music
     */
    @Override
    public void addMusic(Music music) {
        //检查歌手是否存在
        checkSingerCategory(music);
        musicMapper.addMusic(music);
    }

    /**
     * 修改音乐信息
     * @param music
     */
    @Override
    public void updateMusic(Music music) {
        checkSingerCategory(music);
        musicMapper.update(music);
    }

    /**
     * 删除音乐
     * @param ids
     */
    @Override
    @Transactional
    public void deleteMusic(List<Long> ids) {
        //检查歌曲是否关联了专辑
        List<Integer> count = musicMapper.getMusicCountByMusicId(ids);
        for (Integer i : count) {
            if (i > 0) {
                throw new BaseException(MessageConstant.MUSIC_RELATED_ALBUM);
            }
        }
        musicMapper.delete(ids);
    }

    /**
     * 根据分类id查询音乐
     * @param cid
     * @return
     */
    @Override
    public PageResult getMusicListByCid(Long cid) {
        return new PageResult(musicMapper.getMusicCountByCategortId(cid), musicMapper.getMusicListByCid(cid));
    }

    /**
     * 删除收藏的音乐
     * @param cid
     */
    @Override
    public void deleteCollection(Long cid) {
        musicMapper.deleteCollection(cid);
    }

    @Override
    public Music getMusicById(Long cid) {
        return musicMapper.getMusicById(cid);
    }

    /**
     * 检查歌手和分类是否存在
     * @param music
     */
    private void checkSingerCategory(Music music) {
        //检查歌手是否存在
        Singer singer = musicMapper.getSingerById(music.getSingerId());
        if (singer == null) {
            throw new BaseException(MessageConstant.NO_SINGER);
        }

        //检查分类是否存在
        Category category = musicMapper.getCategoryById(music.getCategoryId());
        if (category == null) {
            throw new BaseException(MessageConstant.NO_CATEGORY);
        }
    }

}
