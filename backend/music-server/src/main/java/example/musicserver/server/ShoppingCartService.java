package example.musicserver.server;

import example.musiccommen.result.PageResult;
import example.musicpojo.entity.ShoppingCart;

import java.util.List;

public interface ShoppingCartService {

    /**
     * 添加购物车
     * @param shoppingCart
     */
    void add(ShoppingCart shoppingCart);

    /**
     * 查询所有购物车
     * @return
     */
    PageResult findAll();

    /**
     * 删除购物车
     * @param spid
     */
    void delete(List<Long> spid);

    /**
     * 清空购物车
     */
    void clear();
}
