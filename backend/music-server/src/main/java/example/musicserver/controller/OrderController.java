package example.musicserver.controller;

import example.musiccommen.constant.MessageConstant;
import example.musiccommen.constant.RoleType;
import example.musiccommen.context.ThreadLocalContext;
import example.musiccommen.exception.BaseException;
import example.musiccommen.result.Result;
import example.musicserver.server.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RequestMapping("/order")
@RestController
@Slf4j
@Tag(name = "订单接口")
public class OrderController {

    @Autowired
    private OrderService orderService;

    //用户可用接口：

    /**
     * 添加订单
     *
     * @return
     */
    @PostMapping("/addOrder")
    @Operation(summary = "添加订单")
    public Result add() {
        log.info("添加订单");

        Long role = ThreadLocalContext.getCurrentRole();
        if (role == null) {
            throw new BaseException(MessageConstant.NO_LOGIN);
        }
        orderService.add();

        return Result.success();
    }

    /**
     * 获取订单列表
     */
    @GetMapping
    @Operation(summary = "获取订单列表")
    public Result getOrderList(@RequestParam(value = "page", required = false, defaultValue = "1") Integer page,
                               @RequestParam(value = "pageSize", required = false, defaultValue = "10") Integer pageSize) {
        log.info("获取订单列表");

        Long role = ThreadLocalContext.getCurrentRole();
        if (role == null) {
            throw new BaseException(MessageConstant.NO_LOGIN);
        }

        //只能查询自己的
        Long uid = ThreadLocalContext.getCurrentId();
        return Result.success(orderService.getOrderList(uid, page, pageSize));
    }

    /**
     * 获取订单详情
     */
    @GetMapping("/{oid}")
    @Operation(summary = "获取订单详情")
    public Result getOrderDetail(@PathVariable Long oid) {
        log.info("获取订单详情");

        Long role = ThreadLocalContext.getCurrentRole();
        if (role == null) {
            throw new BaseException(MessageConstant.NO_LOGIN);
        }

        return Result.success(orderService.getOrderDetail(oid));
    }

    //管理员可用接口：

    /**
     * 获取所有订单
     */
    @GetMapping("/all")
    @Operation(summary = "获取所有订单")
    public Result getAllOrderList(@RequestParam(value = "page", required = false, defaultValue = "1") Integer page,
                                  @RequestParam(value = "pageSize", required = false, defaultValue = "10") Integer pageSize) {
        log.info("获取所有订单");

        // 获取当前登录用户角色
        Long role = ThreadLocalContext.getCurrentRole();
        if (role == null) {
            throw new BaseException(MessageConstant.NO_LOGIN);
        }
        if (!role.equals(RoleType.ADMIN)) {
            throw new BaseException(MessageConstant.ROLE_ERROR);
        }

        return Result.success(orderService.getAllOrderList(page, pageSize));
    }

    @PutMapping
    @Operation(summary = "修改订单状态")
    public Result updateOrderStatus(@RequestParam Long oid, @RequestParam Integer status) {
        log.info("修改订单状态");

        // 获取当前登录用户角色
        Long role = ThreadLocalContext.getCurrentRole();
        if (role == null) {
            throw new BaseException(MessageConstant.NO_LOGIN);
        }
        if (!role.equals(RoleType.ADMIN)) {
            throw new BaseException(MessageConstant.ROLE_ERROR);
        }
        orderService.updateOrderStatus(oid, status);
        return Result.success();
    }

}
