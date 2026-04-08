package example.musicserver.controller;

import example.musiccommen.result.Result;
import example.musicpojo.dto.AlbumPageQueryDTO;
import example.musicpojo.dto.MusicPageQueryDTO;
import example.musicpojo.dto.SingerPageQueryDTO;
import example.musicpojo.entity.User;
import example.musicserver.server.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 公开接口
 */
@RestController
@RequestMapping("/open")
@Slf4j
@Tag(name = "公开接口")
public class OpenController {

    @Autowired
    private MusicService musicService;
    @Autowired
    private SingerService singerService;
    @Autowired
    private CategoryService categoryService;
    @Autowired
    private AlbumService albumService;
    @Autowired
    private WebService webService;
    @Autowired
    private UserService userService;

    /**
     * 用户注册
     * @param user
     * @return
     */
    @PostMapping("/user")
    @Operation(summary = "添加用户")
    public Result add(@RequestBody User user) {
        log.info("添加用户");
        userService.add(user);
        return Result.success();
    }

    /**
     * 音乐分页查询
     * @param musicPageQueryDTO
     * @return
     */
    @GetMapping("/music")
    @Operation(summary = "音乐分页查询")
    public Result getMusicList(MusicPageQueryDTO musicPageQueryDTO) {
        log.info("音乐分页查询: {}", musicPageQueryDTO);
        return Result.success(musicService.getMusicList(musicPageQueryDTO));
    }

    @GetMapping("/music/{cid}")
    @Operation(summary = "根据分类查询音乐")
    public Result getMusicListByCid(@PathVariable Long cid) {
        log.info("根据分类查询音乐");
        return Result.success(musicService.getMusicListByCid(cid));
    }

    /**
     * 歌手分页查询
     * @param singerPageQueryDTO
     * @return
     */
    @GetMapping("/singer")
    @Operation(summary = "歌手分页查询")
    public Result getSingerList(SingerPageQueryDTO singerPageQueryDTO) {
        log.info("歌手分页查询");
        return Result.success(singerService.getSingerList(singerPageQueryDTO));
    }

    /**
     * 分类查询
     * @return
     */
    @GetMapping("/category")
    @Operation(summary = "分类查询")
    public Result getCategoryList() {
        log.info("分类查询");
        return Result.success(categoryService.getCategoryList());
    }

    /**
     * 专辑分页查询
     * @return
     */
    @GetMapping("/album")
    @Operation(summary = "专辑查询")
    public Result getAlbumList(AlbumPageQueryDTO albumPageQueryDTO) {
        log.info("专辑查询");
        return Result.success(albumService.getAlbumList(albumPageQueryDTO));
    }

    /**
     * 专辑下辖歌曲
     */
    @GetMapping("/album/music")
    @Operation(summary = "专辑下辖歌曲")
    public Result getAlbumMusic(@RequestParam Long albumId) {
        log.info("专辑下辖歌曲");
        return Result.success(albumService.getAlbumMusic(albumId));
    }

    /**
     * 关于网站
     */
    @GetMapping("/web")
    @Operation(summary = "关于网站")
    public Result getWebInfo() {
        log.info("关于网站");
        return Result.success(webService.get());
    }

    /**
     * 根据专辑id获取专辑下辖歌曲
     */
    @GetMapping("/album/music/{albumId}")
    @Operation(summary = "根据专辑id获取专辑下辖歌曲")
    public Result getAlbumMusic02(@PathVariable Long albumId) {
        log.info("根据专辑id获取专辑下辖歌曲");
        return Result.success(albumService.getAlbumMusic(albumId));
    }

}
