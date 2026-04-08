package example.musicserver.mapper;

import example.musiccommen.constant.OperationType;
import example.musicpojo.entity.OrderDetail;
import example.musicpojo.vo.OrderDetailVO;
import example.musicserver.annotation.AutoFill;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface OrderDetailMapper {

    /**
     * 批量插入
     * @param orderDetails
     */
    void insertBatch(List<OrderDetail> orderDetails);

    /**
     * 根据订单id和用户id查询订单详情
     * @param oid
     * @param uid
     * @return
     */
    List<OrderDetailVO> getOrderDetail(Long oid, Long uid);
}
