package example.musicserver.mapper;

import example.musiccommen.constant.OperationType;
import example.musicpojo.entity.Category;
import example.musicserver.annotation.AutoFill;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CategoryMapper {

    /**
     * 获取所有分类
     * @return
     */
    @Select("select * from music_shop.category")
    List<Category> getCategoryList();

    /**
     * 添加分类
     * @param category
     */
    @AutoFill(value = OperationType.INSERT)
    @Insert("insert into music_shop.category (cname, update_time, create_time) " +
            "values (#{cname}, #{updateTime}, #{createTime})")
    void add(Category category);

    /**
     * 修改分类
     * @param category
     */
    @AutoFill(value = OperationType.UPDATE)
    void update(Category category);

    /**
     * 根据id查询分类是否关联音乐
     * @param ids
     * @return
     */
    List<Integer> getCountByCategoryId(List<Long> ids);

    /**
     * 批量删除
     * @param ids
     */
    void delete(List<Long> ids);
}
