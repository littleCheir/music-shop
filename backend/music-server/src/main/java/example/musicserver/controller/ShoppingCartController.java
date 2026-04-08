package example.musicserver.controller;

import example.musiccommen.constant.MessageConstant;
import example.musiccommen.context.ThreadLocalContext;
import example.musiccommen.exception.BaseException;
import example.musiccommen.result.PageResult;
import example.musiccommen.result.Result;
import example.musicpojo.entity.ShoppingCart;
import example.musicserver.server.ShoppingCartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("/shoppingCart")
@RestController
@Slf4j
@Tag(name = "购物车接口")
public class ShoppingCartController {

    @Autowired
    private ShoppingCartService shoppingCartService;

    //用户可用接口：

    /**
     * 添加购物车
     * @param shoppingCart
     * @return
     */
    @PostMapping
    @Operation(summary = "添加购物车")
    public Result add(@RequestBody ShoppingCart shoppingCart) {
        log.info("添加购物车");

        Long role = ThreadLocalContext.getCurrentRole();
        if (role == null) {
            throw new BaseException(MessageConstant.NO_LOGIN);
        }

        shoppingCartService.add(shoppingCart);
        return Result.success();
    }

    @GetMapping
    @Operation(summary = "查询购物车")
    public Result findAll() {
        log.info("查询购物车");

        Long role = ThreadLocalContext.getCurrentRole();
        if (role == null) {
            throw new BaseException(MessageConstant.NO_LOGIN);
        }

        return Result.success(shoppingCartService.findAll());
    }

    /**
     * 删除购物车中的商品
     * @param spid
     * @return
     */
    @DeleteMapping
    @Operation(summary = "删除购物车中的商品")
    //需要传入spid
    public Result delete(@RequestParam List<Long> ids) {
        log.info("删除购物车中的商品");

        Long role = ThreadLocalContext.getCurrentRole();
        if (role == null) {
            throw new BaseException(MessageConstant.NO_LOGIN);
        }
        shoppingCartService.delete(ids);

        return Result.success();
    }

    @DeleteMapping("/clear")
    @Operation(summary = "清空购物车")
    public Result clear() {
        log.info("清空购物车");

        Long role = ThreadLocalContext.getCurrentRole();
        if (role == null) {
            throw new BaseException(MessageConstant.NO_LOGIN);
        }
        shoppingCartService.clear();

        return Result.success();
    }

}
