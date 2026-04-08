package example.musicserver.server;

import example.musicpojo.entity.Category;

import java.util.List;

public interface CategoryService {

    /**
     * 获取所有分类
     * @return
     */
    List<Category> getCategoryList();

    /**
     * 添加分类
     *
     * @param category
     */
    void add(Category category);

    /**
     * 修改分类
     * @param category
     */
    void update(Category category);

    /**
     * 批量删除
     * @param ids
     */
    void delete(List<Long> ids);
}
