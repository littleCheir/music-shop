package example.musicserver.server.Impl;

import com.github.pagehelper.Page;
import example.musiccommen.context.ThreadLocalContext;
import example.musiccommen.result.PageResult;
import example.musicpojo.entity.Album;
import example.musicpojo.entity.Music;
import example.musicpojo.entity.ShoppingCart;
import example.musicpojo.vo.ShoppingCartVO;
import example.musicserver.mapper.ShoppingCartMapper;
import example.musicserver.server.ShoppingCartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ShoppingCartServiceImpl implements ShoppingCartService {

    @Autowired
    private ShoppingCartMapper shoppingCartMapper;
    @Autowired
    private MusicServiceImpl musicService;
    @Autowired
    private AlbumServiceImpl albumService;

    /**
     * 添加购物车
     * @param shoppingCart
     */
    @Override
    public void add(ShoppingCart shoppingCart) {
        //只能操作自己的购物车
        Long uid = ThreadLocalContext.getCurrentId();
        shoppingCart.setUid(uid);

        shoppingCartMapper.add(shoppingCart);
    }

    /**
     * 查询所有购物车
     * @return
     */
    @Override
    public PageResult findAll() {
        //只能查询自己的购物车
        Long uid = ThreadLocalContext.getCurrentId();
        //总记录数
        long total = shoppingCartMapper.count(uid);
        //查询结果
        List<ShoppingCartVO> result = shoppingCartMapper.findAll(uid);
        for (ShoppingCartVO shoppingCartVO : result) {
            Long moaId = shoppingCartVO.getMoaId();
            Integer price;
            if (shoppingCartVO.getKind() == 1) {
                Album album = albumService.getAlbumById(moaId);
                price = album.getPrice();
            } else {
                Music music = musicService.getMusicById(moaId);
                price = music.getPrice();
            }
            shoppingCartVO.setPrice(Long.valueOf(price));
        }
        return new PageResult(total, result);
    }

    /**
     * 删除购物车
     * @param spid
     */
    @Override
    public void delete(List<Long> spid) {
        shoppingCartMapper.delete(spid);
    }

    /**
     * 清空购物车
     */
    @Override
    public void clear() {
        Long uid = ThreadLocalContext.getCurrentId();
        shoppingCartMapper.clear(uid);
    }

}
