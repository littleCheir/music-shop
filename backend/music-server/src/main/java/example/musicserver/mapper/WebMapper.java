package example.musicserver.mapper;

import example.musiccommen.constant.OperationType;
import example.musicpojo.entity.Web;
import example.musicserver.annotation.AutoFill;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface WebMapper {

    /**
     * 获取关于网站信息
     * @return
     */
    @Select("select * from music_shop.web")
    Web get();

    /**
     * 修改关于网站信息
     * @param web
     */
    void updateWebInfo(Web web);
}
