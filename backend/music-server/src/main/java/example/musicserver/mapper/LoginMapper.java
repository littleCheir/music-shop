package example.musicserver.mapper;

import example.musicpojo.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface LoginMapper {

    /**
     * 登录
     * @param user
     * @return
     */
    @Select("select * from music_shop.user where username = #{username} and password = #{password}")
    User get(User user);

}
