package example.musicserver.server;

import example.musiccommen.result.PageResult;
import example.musicpojo.entity.Order;
import example.musicpojo.entity.OrderDetail;
import example.musicpojo.vo.OrderDetailVO;

import java.util.List;

public interface OrderService {

    /**
     * 添加订单
     */
    void add();

    /**
     * 获取订单列表
     * @param uid
     * @param page
     * @param pageSize
     * @return
     */
    PageResult getOrderList(Long uid, Integer page, Integer pageSize);

    /**
     * 获取订单详情
     * @param oid
     * @return
     */
    List<OrderDetailVO> getOrderDetail(Long oid);

    /**
     * 获取所有订单
     * @param page
     * @param pageSize
     * @return
     */
    PageResult getAllOrderList(Integer page, Integer pageSize);

    /**
     * 修改订单状态
     * @param oid
     * @param status
     * @return
     */
    void updateOrderStatus(Long oid, Integer status);
}
