package example.musicserver.config;

import example.musicserver.interceptor.JwtTokenAdminInterceptor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurationSupport;

@Configuration
@Slf4j
public class JwtConfig extends WebMvcConfigurationSupport {

    @Autowired
    private JwtTokenAdminInterceptor JwtTokenAdminInterceptor;

    @Override
    protected void addInterceptors(InterceptorRegistry registry) {
        log.info("开始注册自定义拦截器...");
        registry.addInterceptor(JwtTokenAdminInterceptor)
                .addPathPatterns("/music/**")
                .addPathPatterns("/user/**")
                .addPathPatterns("/order/**")
                .addPathPatterns("/singer/**")
                .addPathPatterns("/category/**")
                .addPathPatterns("/album/**")
                .addPathPatterns("/shoppingCart/**")
                .addPathPatterns("/web/**");
    }

    /**
     * 放行 Knife4j 相关静态资源
     * @param registry
     */
    @Override
    protected void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/doc.html")
                .addResourceLocations("classpath:/META-INF/resources/");

        registry.addResourceHandler("/webjars/**")
                .addResourceLocations("classpath:/META-INF/resources/webjars/");

        registry.addResourceHandler("/v3/api-docs/**")
                .addResourceLocations("classpath:/META-INF/resources/v3/api-docs/");

        registry.addResourceHandler("/swagger-resources/**")
                .addResourceLocations("classpath:/META-INF/resources/swagger-resources/");

        // 2. 放行项目自身的静态资源（如需要）
        registry.addResourceHandler("/static/**")
                .addResourceLocations("classpath:/static/");
    }

}
