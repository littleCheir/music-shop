package example.musicserver.mapper;

import com.github.pagehelper.Page;
import example.musiccommen.constant.OperationType;
import example.musicpojo.entity.Order;
import example.musicserver.annotation.AutoFill;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface OrderMapper {

    /**
     * 添加订单
     */
    @AutoFill(value = OperationType.INSERT)
    void insert(Order order);

    /**
     * 获取订单列表
     */
    @Select("select * from music_shop.order where uid = #{uid}")
    Page<Order> getOrderList(Long uid);

    /**
     * 获取所有订单
     */
    @Select("select * from music_shop.order")
    Page<Order> getAllOrderList();

    /**
     * 修改订单状态
     */
    @Update("update music_shop.order set status = #{status} where oid = #{oid}")
    void updateOrderStatus(Long oid, Integer status);
}
