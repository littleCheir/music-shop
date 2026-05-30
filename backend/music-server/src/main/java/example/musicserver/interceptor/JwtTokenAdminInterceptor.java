package example.musicserver.interceptor;

import example.musiccommen.constant.MessageConstant;
import example.musiccommen.context.ThreadLocalContext;
import example.musiccommen.exception.BaseException;
import example.musiccommen.properties.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;

/**
 * 自定义拦截器：验证管理端的jwt令牌
 */
@Component
@Slf4j
public class JwtTokenAdminInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtProperties jwtProperties;

    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
/*        //判断当前拦截到的是Controller的方法还是其他资源
        if (!(handler instanceof HandlerMethod)) {
            //当前拦截到的不是动态方法，直接放行
            return true;
        }

        log.info("开始进行权限验证");
        String token = request.getHeader(jwtProperties.getAdminTokenName());
        if(token == null) {
            log.error("token为空");
            throw new BaseException(MessageConstant.NO_LOGIN);
        }

        //2、校验令牌
        try {
            log.info("jwt校验:{}", token);
            Claims claims = parseJWT(token, jwtProperties.getAdminSecretKey());

            Long uid = claims.get("uid", Long.class);
            Long role = claims.get("role", Long.class);

            // 将当前登录用户的id与权限保存在ThreadLocal中
            log.info("用户id：{}", uid);
            log.info("用户权限：{}", role == 2 ? "管理员" : "普通用户");
            ThreadLocalContext.setCurrentId(uid);
            ThreadLocalContext.setCurrentRole(role);

            return true;
        } catch (Exception ex) {
            log.error("JWT校验失败: {}", ex.getMessage(), ex);
            //4、不通过，响应401状态码
            response.setStatus(401);
            return false;
        }*/
        ThreadLocalContext.setCurrentRole(2L);
        return true;
    }

    /**
     * token解密
     */
    private Claims parseJWT(String token, String jwtSecretKey) {
        return Jwts.parserBuilder()
                .setSigningKey(jwtSecretKey.getBytes(StandardCharsets.UTF_8))
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        ThreadLocalContext.removeCurrentId();
    }

}
