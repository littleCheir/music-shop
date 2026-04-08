package example.musicserver.mapper;

import com.github.pagehelper.Page;
import example.musiccommen.constant.OperationType;
import example.musiccommen.result.PageResult;
import example.musicpojo.entity.ShoppingCart;
import example.musicpojo.vo.ShoppingCartVO;
import example.musicserver.annotation.AutoFill;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ShoppingCartMapper {

    /**
     * 添加购物车
     * @param shoppingCart
     */
    @AutoFill(value = OperationType.INSERT)
    @Insert("insert into music_shop.shopping_cart(uid, kind, moa_id, create_time, update_time) " +
            "values(#{uid}, #{kind}, #{moaId}, #{createTime}, #{updateTime})")
    void add(ShoppingCart shoppingCart);

    /**
     * 查询所有购物车
     * @param uid
     * @return
     */
    List<ShoppingCartVO> findAll(Long uid);

    /**
     * 查询购物车数量
     * @return
     */
    @Select("select count(*) from music_shop.shopping_cart where uid = #{uid}")
    long count(Long uid);

    /**
     * 删除购物车
     * @param spid
     */
    void delete(List<Long> spid);

    /**
     * 清空购物车
     */
    @Delete("delete from music_shop.shopping_cart where uid = #{uid}")
    void clear(Long uid);

    /**
     * 根据用户id查询购物车
     * @param uid
     * @return
     */
    List<ShoppingCart> getByUid(Long uid);

}
