package example.musicserver.aspect;

import java.lang.reflect.Method;
import java.time.LocalDateTime;

import example.musiccommen.constant.OperationType;
import example.musicserver.annotation.AutoFill;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class AutoFillAspect {

    @Pointcut("execution(* example.musicserver.mapper.*.*(..)) && @annotation(example.musicserver.annotation.AutoFill)")
    public void autoFillPointCut1() {}

    /**
     * 拦截需要自动填充的公共字段
     * @param joinPoint
     */
    @Before("autoFillPointCut1()")
    public void autoFill(JoinPoint joinPoint) {
        log.info("自动填充");

        //获取被拦截方法的数据库操作类型
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        AutoFill autoFill = signature.getMethod().getAnnotation(AutoFill.class);
        OperationType operationType = autoFill.value();

        //获取被拦截方法的参数--实体类
        Object[] args = joinPoint.getArgs();
        Object entity = args[0];

        //准备赋值数据
        LocalDateTime now = LocalDateTime.now();

        //根据不同操作类型，对对应属性通过反射赋值
        if(operationType == OperationType.INSERT) {
            try {
                Method setCreateTime = entity.getClass().getDeclaredMethod("setCreateTime", LocalDateTime.class);
                Method setUpdateTime = entity.getClass().getDeclaredMethod("setUpdateTime", LocalDateTime.class);
                //赋值
                setCreateTime.invoke(entity, now);
                setUpdateTime.invoke(entity, now);

            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        } else if(operationType == OperationType.UPDATE) {
            try {
                Method setUpdateTime = entity.getClass().getDeclaredMethod("setUpdateTime", LocalDateTime.class);
                //赋值
                setUpdateTime.invoke(entity, now);

            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

    }

}
