package example.musicserver.mapper;

import com.github.pagehelper.Page;
import example.musiccommen.constant.OperationType;
import example.musicpojo.dto.SingerPageQueryDTO;
import example.musicpojo.entity.Singer;
import example.musicserver.annotation.AutoFill;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SingerMapper {

    /**
     * 歌手分页查询
     * @param singerPageQueryDTO
     * @return
     */
    Page<Singer> getSingerList(SingerPageQueryDTO singerPageQueryDTO);

    /**
     * 添加歌手
     * @param singer
     */
    @AutoFill(value = OperationType.INSERT)
    @Insert("insert into music_shop.singer(sname, gender, create_time, update_time) " +
            "values(#{sname}, #{gender}, #{createTime}, #{updateTime})")
    void add(Singer singer);

    /**
     * 修改歌手
     * @param singer
     */
    void update(Singer singer);

    /**
     * 根据id查询歌手是否关联音乐
     * @param ids
     */
    List<Integer> getMusicCountBySingerId(List<Long> ids);

    /**
     * 批量删除
     * @param ids
     */
    void delete(List<Long> ids);

    /**
     * 根据id查询
     * @param sid
     * @return
     */
    @Select("select * from music_shop.singer where singer_id = #{sid}")
    Singer getById(Long sid);
}
