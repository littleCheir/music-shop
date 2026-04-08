package example.musicserver.controller;

import example.musiccommen.constant.MessageConstant;
import example.musiccommen.constant.RoleType;
import example.musiccommen.context.ThreadLocalContext;
import example.musiccommen.exception.BaseException;
import example.musiccommen.result.PageResult;
import example.musiccommen.result.Result;
import example.musicpojo.dto.CollectionPageQueryDTO;
import example.musicpojo.entity.Collection;
import example.musicpojo.entity.Music;
import example.musicserver.server.MusicService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("/music")
@RestController
@Slf4j
@Tag(name = "音乐接口")
public class MusicController {

    @Autowired
    private MusicService musicService;

    //用户可用接口：

    /**
     * 添加收藏音乐
     */
    @PostMapping("/collection")
    @Operation(summary = "添加收藏音乐")
    public Result addCollectMusic(@RequestBody Collection collection) {
        log.info("添加收藏音乐");

        Long role = ThreadLocalContext.getCurrentRole();
        if (role == null) {
            throw new BaseException(MessageConstant.NO_LOGIN);
        }

        musicService.addCollectMusic(collection);
        return Result.success();
    }

    /**
     * 收藏分页查询，只能查询自己的
     */
    @PostMapping("/collection/page")
    @Operation(summary = "收藏分页查询")
    //kind必须传入
    public Result getCollectionList(@RequestBody CollectionPageQueryDTO collectionPageQueryDTO) {
        log.info("收藏分页查询");

        if(collectionPageQueryDTO.getKind() == null) {
            throw new BaseException(MessageConstant.PARAM_ERROR);
        }

        Long role = ThreadLocalContext.getCurrentRole();
        if (role == null) {
            throw new BaseException(MessageConstant.NO_LOGIN);
        }

        PageResult result = musicService.getCollectionList(collectionPageQueryDTO);

        return Result.success(result);
    }

    /**
     * 删除收藏的音乐
     * @param cid
     * @return
     */
    @DeleteMapping("/collection")
    @Operation(summary = "删除收藏的音乐")
    public Result deleteCollection(Long cid) {
        log.info("删除收藏的音乐");
        Long role = ThreadLocalContext.getCurrentRole();
        if (role == null) {
            throw new BaseException(MessageConstant.NO_LOGIN);
        }
        musicService.deleteCollection(cid);
        return Result.success();
    }

    //管理员可用接口：

    /**
     * 添加音乐
     * @param music
     * @return
     */
    @PostMapping
    @Operation(summary = "添加音乐")
    public Result addMusic(@RequestBody Music music) {
        log.info("添加音乐");

        Long role = ThreadLocalContext.getCurrentRole();
        if (role == null) {
            throw new BaseException(MessageConstant.NO_LOGIN);
        }
        if (!role.equals(RoleType.ADMIN)) {
            throw new BaseException(MessageConstant.ROLE_ERROR);
        }

        musicService.addMusic(music);
        return Result.success();
    }

    /**
     * 修改音乐
     * @param music
     * @return
     */
    @PutMapping
    @Operation(summary = "修改音乐")
    public Result updateMusic(@RequestBody Music music) {
        log.info("修改音乐");
        Long role = ThreadLocalContext.getCurrentRole();
        if (role == null) {
            throw new BaseException(MessageConstant.NO_LOGIN);
        }
        if (!role.equals(RoleType.ADMIN)) {
            throw new BaseException(MessageConstant.ROLE_ERROR);
        }
        musicService.updateMusic(music);
        return Result.success();
    }

    /**
     * 删除音乐
     * @param ids
     * @return
     */
    @DeleteMapping
    @Operation(summary = "删除音乐")
    public Result deleteMusic(@RequestParam List<Long> ids) {
        log.info("删除音乐");

        Long role = ThreadLocalContext.getCurrentRole();
        if (role == null) {
            throw new BaseException(MessageConstant.NO_LOGIN);
        }
        if (!role.equals(RoleType.ADMIN)) {
            throw new BaseException(MessageConstant.ROLE_ERROR);
        }

        musicService.deleteMusic(ids);
        return Result.success();
    }

    /**
     * 根据id查询音乐
     * @param cid
     * @return
     */
    @GetMapping("/{cid}")
    @Operation(summary = "根据id查询音乐")
    public Result getMusicById(@PathVariable Long cid) {
        log.info("根据id查询音乐");

        Long role = ThreadLocalContext.getCurrentRole();
        if (role == null) {
            throw new BaseException(MessageConstant.NO_LOGIN);
        }
        if (!role.equals(RoleType.ADMIN)) {
            throw new BaseException(MessageConstant.ROLE_ERROR);
        }

        Music music = musicService.getMusicById(cid);
        return Result.success(music);
    }

}
