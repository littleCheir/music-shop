package example.musicserver.server.Impl;

import example.musiccommen.constant.MessageConstant;
import example.musiccommen.exception.BaseException;
import example.musicpojo.entity.Category;
import example.musicserver.mapper.CategoryMapper;
import example.musicserver.server.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryMapper categoryMapper;

    /**
     * 获取所有分类
     * @return
     */
    @Override
    public List<Category> getCategoryList() {
        return categoryMapper.getCategoryList();
    }

    /**
     * 添加分类
     *
     * @param category
     */
    @Override
    public void add(Category category) {
        categoryMapper.add(category);
    }

    /**
     * 修改分类
     * @param category
     */
    @Override
    public void update(Category category) {
        categoryMapper.update(category);
    }

    /**
     * 删除分类
     * @param ids
     */
    @Override
    @Transactional
    public void delete(List<Long> ids) {
        //检查分类是否关联了音乐，如果有则删除失败
        List<Integer> count = categoryMapper.getCountByCategoryId(ids);
        for (Integer i : count) {
            if (i > 0) {
                throw new BaseException(MessageConstant.CATEGORY_RELATED_MUSIC);
            }
        }
        categoryMapper.delete(ids);
    }
}
