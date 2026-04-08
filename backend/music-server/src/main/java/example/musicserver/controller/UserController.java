package example.musicserver.controller;

import example.musiccommen.constant.MessageConstant;
import example.musiccommen.constant.RoleType;
import example.musiccommen.exception.BaseException;
import example.musiccommen.result.Result;
import example.musicpojo.dto.UserPageQueryDTO;
import example.musicpojo.entity.User;
import example.musicserver.server.UserService;
import example.musiccommen.context.ThreadLocalContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user")
@Slf4j
@Tag(name = "用户、管理员、游客接口")
public class UserController {

    @Autowired
    private UserService userService;

    //用户可用接口：
    @PostMapping("/pas")
    @Operation(summary = "修改密码")
    //给password，用 ?数据名=数据值 访问接口
    public Result updatePassword(String password) {
        log.info("修改密码");

        Long role = ThreadLocalContext.getCurrentRole();
        if (role == null) {
            throw new BaseException(MessageConstant.NO_LOGIN);
        }

        userService.updatePassword(password);
        return Result.success();
    }

    //管理员可用接口：

    /**
     * 添加用户
     * @param user
     * @return
     */
    @PostMapping
    @Operation(summary = "添加用户")
    public Result addUser(@RequestBody User user) {
        log.info("添加用户");

        // 获取当前登录用户角色
        Long role = ThreadLocalContext.getCurrentRole();
        if (role == null) {
            throw new BaseException(MessageConstant.NO_LOGIN);
        }
        if (!role.equals(RoleType.ADMIN)) {
            throw new BaseException(MessageConstant.ROLE_ERROR);
        }

        userService.add(user);
        return Result.success();
    }

    /**
     * 查询所有用户
     * @return
     */
    @GetMapping("/page")
    @Operation(summary = "查询用户")
    public Result findAll(UserPageQueryDTO  userPageQueryDTO) {
        log.info("查询用户");

        // 获取当前登录用户角色
        Long role = ThreadLocalContext.getCurrentRole();
        if (role == null) {
            throw new BaseException(MessageConstant.NO_LOGIN);
        }
        if (!role.equals(RoleType.ADMIN)) {
            throw new BaseException(MessageConstant.ROLE_ERROR);
        }

        return Result.success(userService.getByCondition(userPageQueryDTO));
    }

    /**
     * 修改用户信息
     * @param user
     * @return
     */
    @PutMapping
    @Operation(summary = "修改用户信息")
    //需要传入uid
    public Result update(@RequestBody User user) {
        log.info("修改用户信息");

        // 获取当前登录用户角色
        Long role = ThreadLocalContext.getCurrentRole();
        if (role == null) {
            throw new BaseException(MessageConstant.NO_LOGIN);
        }
        if (!role.equals(RoleType.ADMIN)) {
            throw new BaseException(MessageConstant.ROLE_ERROR);
        }

        userService.update(user);
        return Result.success();
    }

    /**
     * 删除用户，支持批量删除
     */
    @DeleteMapping
    @Operation(summary = "删除用户")
    public Result delete(@RequestParam List<Long> ids) {
        log.info("删除用户: {}", ids);

        // 获取当前登录用户角色
        Long role = ThreadLocalContext.getCurrentRole();
        if (role == null) {
            throw new BaseException(MessageConstant.NO_LOGIN);
        }
        if (!role.equals(RoleType.ADMIN)) {
            throw new BaseException(MessageConstant.ROLE_ERROR);
        }

        userService.delete(ids);

        return Result.success();
    }

    /**
     * 禁用启用账号, 修改权限
     * @param user
     * @return
     */
    @PostMapping("/statusOrRole")
    @Operation(summary = "禁用启用账号, 修改权限")
    public Result startOrStop(@RequestBody User user) {
        log.info("禁用启用账号, 修改权限");
        userService.update(user);
        return Result.success();
    }

    @GetMapping("/{uid}")
    @Operation(summary = "根据查询用户")
    public Result findById(@PathVariable Long uid) {
        log.info("根据查询用户");
        return Result.success(userService.findById(uid));
    }

}
