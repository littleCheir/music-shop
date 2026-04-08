package example.musicserver.controller;

import example.musiccommen.constant.MessageConstant;
import example.musiccommen.constant.RoleType;
import example.musiccommen.context.ThreadLocalContext;
import example.musiccommen.exception.BaseException;
import example.musiccommen.result.Result;
import example.musicpojo.entity.Singer;
import example.musicserver.server.SingerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("/singer")
@RestController
@Slf4j
@Tag(name = "歌手接口")
public class SingerController {

    @Autowired
    private SingerService singerService;

    //管理员可用接口：

    /**
     * 添加歌手
     * @param singer
     * @return
     */
    @PostMapping
    @Operation(summary = "添加歌手")
    public Result add(@RequestBody Singer singer) {
        log.info("添加歌手");

        // 获取当前登录用户角色
        Long role = ThreadLocalContext.getCurrentRole();
        if (role == null) {
            throw new BaseException(MessageConstant.NO_LOGIN);
        }
        if (!role.equals(RoleType.ADMIN)) {
            throw new BaseException(MessageConstant.ROLE_ERROR);
        }

        singerService.add(singer);

        return Result.success();
    }

    /**
     * 修改歌手
     * @param singer
     * @return
     */
    @PutMapping
    @Operation(summary = "修改歌手")
    public Result update(@RequestBody Singer singer) {
        log.info("修改歌手");

        // 获取当前登录用户角色
        Long role = ThreadLocalContext.getCurrentRole();
        if (role == null) {
            throw new BaseException(MessageConstant.NO_LOGIN);
        }
        if (!role.equals(RoleType.ADMIN)) {
            throw new BaseException(MessageConstant.ROLE_ERROR);
        }

        singerService.update(singer);
        return Result.success();
    }

    /**
     * 删除歌手
     * @param ids
     * @return
     */
    @DeleteMapping
    @Operation(summary = "删除歌手")
    public Result delete(@RequestParam List<Long> ids) {
        log.info("删除歌手");

        // 获取当前登录用户角色
        Long role = ThreadLocalContext.getCurrentRole();
        if (role == null) {
            throw new BaseException(MessageConstant.NO_LOGIN);
        }
        if (!role.equals(RoleType.ADMIN)) {
            throw new BaseException(MessageConstant.ROLE_ERROR);
        }

        singerService.delete(ids);
        return Result.success();
    }

    /**
     * 根据id查询歌手
     * @param sid
     * @return
     */
    @GetMapping("/{sid}")
    @Operation(summary = "根据id查询歌手")
    public Result getById(@PathVariable Long sid) {
        log.info("根据id查询歌手");
        Singer singer = singerService.getById(sid);
        return Result.success(singer);
    }

}
