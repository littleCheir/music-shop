package example.musicserver.server.Impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import example.musiccommen.constant.MessageConstant;
import example.musiccommen.exception.BaseException;
import example.musiccommen.result.PageResult;
import example.musicpojo.dto.AlbumAddDTO;
import example.musicpojo.dto.AlbumPageQueryDTO;
import example.musicpojo.entity.Album;
import example.musicpojo.entity.AlbumMusic;
import example.musicpojo.entity.Music;
import example.musicpojo.vo.AlbumMusicDetailVO;
import example.musicpojo.vo.AlbumPageQueryVO;
import example.musicserver.mapper.AlbumMapper;
import example.musicserver.server.AlbumService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
public class AlbumServiceImpl implements AlbumService {

    @Autowired
    private AlbumMapper albumMapper;

    /**
     * 专辑分页查询
     * @param albumPageQueryDTO
     * @return
     */
    @Override
    public PageResult getAlbumList(AlbumPageQueryDTO albumPageQueryDTO) {
        int page = albumPageQueryDTO.getPage() == null ? 1 : albumPageQueryDTO.getPage();
        int pageNum = albumPageQueryDTO.getPageSize() == null ? 10 : albumPageQueryDTO.getPageSize();
        PageHelper.startPage(page, pageNum);
        Page<AlbumPageQueryVO> result = albumMapper.getAlbumList(albumPageQueryDTO);

        return new PageResult(result.getTotal(), result.getResult());
    }

    /**
     * 添加专辑
     *
     * @param albumAddDTO
     */
    @Override
    @Transactional
    public void addAlbum(AlbumAddDTO albumAddDTO) {
        //创建专辑，添加到专辑表中
        Album album = Album.builder()
                .aname(albumAddDTO.getAname())
                .singerId(albumAddDTO.getSingerId())
                .price(albumAddDTO.getPrice())
                .build();
        albumMapper.addAlbum(album);

        //添加专辑下辖的音乐
        Long albumId = album.getAlbumId();
        List<AlbumMusic> MusicList = albumAddDTO.getMusicList();
        if(MusicList == null) {
            throw new BaseException(MessageConstant.NO_MUSIC);
        }
        for (AlbumMusic albumMusic : MusicList) {
            albumMusic.setAlbumId(albumId);
        }
        albumMapper.addAlbumMusic(MusicList);

    }

    /**
     * 修改专辑
     *
     * @param albumAddDTO
     */
    @Override
    @Transactional
    public void updateAlbum(AlbumAddDTO albumAddDTO) {
        //创建专辑，修改专辑表
        Album album = Album.builder()
                .albumId(albumAddDTO.getAlbumId())
                .aname(albumAddDTO.getAname())
                .singerId(albumAddDTO.getSingerId())
                .price(albumAddDTO.getPrice())
                .build();
        albumMapper.updateAlbum(album);

        //添加专辑下辖的音乐
        List<AlbumMusic> MusicList = albumAddDTO.getMusicList();
        if(MusicList.isEmpty()) {
            throw new BaseException(MessageConstant.NO_MUSIC);
        }

        //删除专辑下辖的音乐
        albumMapper.deleteAlbumMusic(albumAddDTO.getAlbumId());
        log.info(MusicList.toString());
        //重新添加
        albumMapper.addAlbumMusic(MusicList);
    }

    /**
     * 删除专辑
     *
     * @param albumId
     */
    @Override
    @Transactional
    public void deleteAlbum(Long albumId) {
        albumMapper.deleteAlbumMusic(albumId);
        albumMapper.deleteAlbum(albumId);
    }

    /**
     * 专辑下辖的音乐
     *
     * @param albumId
     * @return
     */
    @Override
    public List<AlbumMusicDetailVO> getAlbumMusic(Long albumId) {
        return albumMapper.getAlbumMusic(albumId);
    }

    @Override
    public Album getAlbumById(Long aid) {
        return albumMapper.getAlbumById(aid);
    }

}
