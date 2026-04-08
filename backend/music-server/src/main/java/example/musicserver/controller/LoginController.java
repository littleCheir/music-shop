package example.musicserver.controller;

import example.musiccommen.constant.RoleType;
import example.musiccommen.exception.LoginException;
import example.musiccommen.properties.JwtProperties;
import example.musiccommen.result.Result;
import example.musicpojo.entity.User;
import example.musicpojo.vo.LoginVO;
import example.musicserver.server.LoginService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import example.musiccommen.constant.MessageConstant;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/login")
@Slf4j
@Tag(name = "登录接口")
public class LoginController {

    @Autowired
    private JwtProperties jwtProperties;
    @Autowired
    private LoginService loginService;

    /**
     * 登录
     * @param user
     * @return
     */
    @PostMapping
    @Operation(summary = "登录")
    public Result login(@RequestBody User user) {
        log.info("开始登录");
        // 查询数据库，验证用户名密码
        User findUser = loginService.login(user);

        if (findUser == null) {
            throw new LoginException(MessageConstant.LOGIN_FAILED);
        }
        if(findUser.getStatus() == 1) {
            throw new LoginException(MessageConstant.USER_STATUS_ERROR);
        }
        if (findUser.getUid() == null) {
            throw new LoginException("用户ID不存在");
        }
        if (findUser.getRole() == null) {
            throw new LoginException("用户角色未设置");
        }

        Long uid = findUser.getUid();
        Long role = findUser.getRole().equals(RoleType.ADMIN) ? 1L : 0;

        // 签名算法
        SignatureAlgorithm signatureAlgorithm = SignatureAlgorithm.HS256;

        // jwt过期时间
        long expMillis = System.currentTimeMillis() + jwtProperties.getAdminTtl();
        Date exp = new Date(expMillis);
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", findUser.getRole());
        claims.put("uid", findUser.getUid());

        // token
        String token = Jwts.builder()
                .setClaims(claims)
                .signWith(signatureAlgorithm, jwtProperties.getAdminSecretKey().getBytes(StandardCharsets.UTF_8))
                .setExpiration(exp)
                .compact();

        LoginVO loginVO = LoginVO.builder()
                .token(token)
                .uid(uid)
                .role(role)
                .build();

        return Result.success(loginVO);
    }
}
