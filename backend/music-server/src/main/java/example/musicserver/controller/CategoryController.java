package example.musicserver.controller;

import example.musiccommen.constant.MessageConstant;
import example.musiccommen.constant.RoleType;
import example.musiccommen.context.ThreadLocalContext;
import example.musiccommen.exception.BaseException;
import example.musiccommen.result.Result;
import example.musicpojo.entity.Category;
import example.musicserver.server.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/category")
@Slf4j
@Tag(name = "分类接口")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    //管理员可用接口：

    /**
     * 添加分类
     * @param category
     * @return
     */
    @PostMapping
    @Operation(summary = "添加分类")
    public Result add(@RequestBody Category category) {
        log.info("添加分类");

        // 获取当前登录用户角色
        Long role = ThreadLocalContext.getCurrentRole();
        if (role == null) {
            throw new BaseException(MessageConstant.NO_LOGIN);
        }
        if (!role.equals(RoleType.ADMIN)) {
            throw new BaseException(MessageConstant.ROLE_ERROR);
        }

        categoryService.add(category);
        return Result.success();
    }

    /**
     * 修改分类
     * @param category
     * @return
     */
    @PutMapping
    @Operation(summary = "修改分类")
    public Result update(@RequestBody Category category) {
        log.info("修改分类");

        // 获取当前登录用户角色
        Long role = ThreadLocalContext.getCurrentRole();
        if (role == null) {
            throw new BaseException(MessageConstant.NO_LOGIN);
        }
        if (!role.equals(RoleType.ADMIN)) {
            throw new BaseException(MessageConstant.ROLE_ERROR);
        }

        categoryService.update(category);
        return Result.success();
    }

    /**
     * 删除分类
     * @param ids
     * @return
     */
    @DeleteMapping
    @Operation(summary = "删除分类")
    public Result delete(@RequestParam List<Long> ids) {
        log.info("删除分类");

        // 获取当前登录用户角色
        Long role = ThreadLocalContext.getCurrentRole();
        if (role == null) {
            throw new BaseException(MessageConstant.NO_LOGIN);
        }
        if (!role.equals(RoleType.ADMIN)) {
            throw new BaseException(MessageConstant.ROLE_ERROR);
        }

        categoryService.delete(ids);
        return Result.success();
    }

}
