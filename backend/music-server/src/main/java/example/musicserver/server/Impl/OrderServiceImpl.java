package example.musicserver.server.Impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import example.musiccommen.constant.OrderStatus;
import example.musiccommen.context.ThreadLocalContext;
import example.musiccommen.result.PageResult;
import example.musicpojo.entity.Order;
import example.musicpojo.entity.OrderDetail;
import example.musicpojo.entity.ShoppingCart;
import example.musicpojo.vo.OrderDetailVO;
import example.musicserver.mapper.OrderDetailMapper;
import example.musicserver.mapper.OrderMapper;
import example.musicserver.mapper.ShoppingCartMapper;
import example.musicserver.server.OrderService;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private ShoppingCartMapper shoppingCartMapper;
    @Autowired
    private OrderDetailMapper orderDetailMapper;

    /**
     * 添加订单
     */
    @Override
    @Transactional
    public void add() {
        //从购物车中获取数据
        Long uid = ThreadLocalContext.getCurrentId();
        List<ShoppingCart> carts = shoppingCartMapper.getByUid(uid);
        List<OrderDetail> orderDetails = new ArrayList<>();
        for(ShoppingCart cart : carts) {
            OrderDetail orderDetail = OrderDetail.builder()
                    .kind(cart.getKind())
                    .moaId(cart.getMoaId())
                    .price(cart.getMaoPrice())
                    .build();
            orderDetails.add(orderDetail);
        }
        //创建添加订单
        Integer sum = 0;
        for(OrderDetail orderDetail : orderDetails) {
            sum += orderDetail.getPrice();
        }
        Order order = Order.builder()
                .uid(uid)
                .price(sum)
                .status(OrderStatus.PAID) //默认已支付
                .build();
        orderMapper.insert(order);

        //将获取出来的购物车数据添加到order_detail表中
        for(OrderDetail orderDetail : orderDetails) {
            orderDetail.setOid(order.getOid());
        }
        orderDetailMapper.insertBatch(orderDetails);

        //从购物车中清空该用户数据
        shoppingCartMapper.clear(uid);

    }

    /**
     * 获取订单列表
     * @param uid
     * @param page
     * @param pageSize
     * @return
     */
    @Override
    public PageResult getOrderList(Long uid, Integer page, Integer pageSize) {
        PageHelper.startPage(page, pageSize);
        Page<Order> orders = orderMapper.getOrderList(uid);
        return new PageResult(orders.getTotal(), orders.getResult());
    }

    /**
     * 获取订单详情
     * @param oid
     * @return
     */
    @Override
    public List<OrderDetailVO> getOrderDetail(Long oid) {
        Long uid = ThreadLocalContext.getCurrentId();
        return orderDetailMapper.getOrderDetail(oid, uid);
    }

    /**
     * 获取所有订单列表
     * @param page
     * @param pageSize
     * @return
     */
    @Override
    public PageResult getAllOrderList(Integer page, Integer pageSize) {
        PageHelper.startPage(page, pageSize);
        Page<Order> orders = orderMapper.getAllOrderList();
        return new PageResult(orders.getTotal(), orders.getResult());
    }

    /**
     * 修改订单状态
     * @param oid
     * @param status
     * @return
     */
    @Override
    public void updateOrderStatus(Long oid, Integer status) {
        orderMapper.updateOrderStatus(oid, status);
    }

}
