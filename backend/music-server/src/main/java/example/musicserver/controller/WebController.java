package example.musicserver.controller;

import example.musiccommen.constant.MessageConstant;
import example.musiccommen.constant.RoleType;
import example.musiccommen.context.ThreadLocalContext;
import example.musiccommen.exception.BaseException;
import example.musiccommen.result.Result;
import example.musicpojo.entity.Web;
import example.musicserver.server.WebService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("/web")
@RestController
@Slf4j
@Tag(name = "网站信息接口")
public class WebController {

    @Autowired
    private WebService webService;

    //管理员可用接口：

    /**
     * 更新网站信息
     * @return
     */
    @PutMapping
    @Operation(summary = "更新网站信息")
    public Result updateWebInfo(@RequestBody Web web) {
        log.info("更新网站信息");

        // 获取当前登录用户角色
        Long role = ThreadLocalContext.getCurrentRole();
        if (role == null) {
            throw new BaseException(MessageConstant.NO_LOGIN);
        }
        if (!role.equals(RoleType.ADMIN)) {
            throw new BaseException(MessageConstant.ROLE_ERROR);
        }
        webService.updateWebInfo(web);

        return Result.success();
    }

}
