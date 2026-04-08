package example.musicserver.server;

import example.musicpojo.dto.SingerPageQueryDTO;
import example.musicpojo.entity.Singer;

import java.util.List;

public interface SingerService {

    /**
     * 歌手分页查询
     * @param singerPageQueryDTO
     * @return
     */
    Object getSingerList(SingerPageQueryDTO singerPageQueryDTO);

    /**
     * 添加歌手
     * @param singer
     */
    void add(Singer singer);

    /**
     * 修改歌手
     * @param singer
     */
    void update(Singer singer);

    /**
     * 删除歌手
     * @param ids
     */
    void delete(List<Long> ids);

    /**
     * 根据id查询歌手
     * @param sid
     * @return
     */
    Singer getById(Long sid);
}
