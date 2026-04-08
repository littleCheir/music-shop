package example.musicserver.mapper;

import com.github.pagehelper.Page;
import example.musiccommen.constant.OperationType;
import example.musicpojo.entity.User;
import example.musicserver.annotation.AutoFill;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserMapper {

    /**
     * 添加用户
     * @param user
     */
    @AutoFill(value = OperationType.INSERT)
    @Insert("insert into music_shop.user (username, password, gender, phone, update_time, create_time) " +
            "values (#{username}, #{password}, #{gender}, #{phone}, #{updateTime}, #{createTime})")
    void add(User user);

    /**
     * 修改用户信息
     * @param user
     */
    @AutoFill(value = OperationType.UPDATE)
    void update(User user);

    /**
     * 根据条件查询用户
     * @param user
     * @return
     */
    Page getByCondition(User user);

    /**
     * 批量删除用户
     * @param ids
     */
    void delete(List<Long> ids);

    /**
     * 根据id查询用户
     * @param uid
     * @return
     */
    @Select("select * from music_shop.user where uid = #{uid}")
    User findById(Long uid);
}
