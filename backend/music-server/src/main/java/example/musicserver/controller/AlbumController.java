package example.musicserver.controller;

import example.musiccommen.constant.MessageConstant;
import example.musiccommen.constant.RoleType;
import example.musiccommen.context.ThreadLocalContext;
import example.musiccommen.exception.BaseException;
import example.musiccommen.result.Result;
import example.musicpojo.dto.AlbumAddDTO;
import example.musicpojo.dto.AlbumPageQueryDTO;
import example.musicpojo.entity.Album;
import example.musicserver.server.AlbumService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RequestMapping("/album")
@RestController
@Slf4j
@Tag(name = "专辑接口")
public class AlbumController {

    @Autowired
    private AlbumService albumService;

    //管理员可用接口：

    /**
     * 添加专辑
     * @param albumAddDTO
     * @return
     */
    @PostMapping
    @Operation(summary = "添加专辑")
    public Result addAlbum(@RequestBody AlbumAddDTO albumAddDTO) {
        log.info("添加专辑");

        // 获取当前登录用户角色
        Long role = ThreadLocalContext.getCurrentRole();
        if (role == null) {
            throw new BaseException(MessageConstant.NO_LOGIN);
        }
        if (!role.equals(RoleType.ADMIN)) {
            throw new BaseException(MessageConstant.ROLE_ERROR);
        }
        albumService.addAlbum(albumAddDTO);

        return Result.success();
    }

    /**
     * 修改专辑
     * @param albumAddDTO
     * @return
     */
    @PutMapping
    @Operation(summary = "修改专辑")
    //前端传入的参数中，对musicList也要传入专辑Id
    public Result updateAlbum(@RequestBody AlbumAddDTO albumAddDTO) {
        log.info("修改专辑");

        // 获取当前登录用户角色
        Long role = ThreadLocalContext.getCurrentRole();
        if (role == null) {
            throw new BaseException(MessageConstant.NO_LOGIN);
        }
        if (!role.equals(RoleType.ADMIN)) {
            throw new BaseException(MessageConstant.ROLE_ERROR);
        }

        albumService.updateAlbum(albumAddDTO);
        return Result.success();
    }

    /**
     * 删除专辑
     * @param albumId
     * @return
     */
    @DeleteMapping("/{albumId}")
    @Operation(summary = "删除专辑")
    public Result deleteAlbum(@PathVariable Long albumId) {
        log.info("删除专辑");

        // 获取当前登录用户角色
        Long role = ThreadLocalContext.getCurrentRole();
        if (role == null) {
            throw new BaseException(MessageConstant.NO_LOGIN);
        }
        if (!role.equals(RoleType.ADMIN)) {
            throw new BaseException(MessageConstant.ROLE_ERROR);
        }

        albumService.deleteAlbum(albumId);
        return Result.success();
    }

    /**
     * 根据id查询专辑
     * @param aid
     * @return
     */
    @GetMapping("/{aid}")
    @Operation(summary = "根据id查询专辑")
    public Result getAlbumById(@PathVariable Long aid) {
        log.info("根据id查询专辑");

        Album album = albumService.getAlbumById(aid);
        return Result.success(album);
    }

}
