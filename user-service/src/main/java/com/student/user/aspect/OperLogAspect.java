package com.student.user.aspect;

import cn.dev33.satoken.stp.StpUtil;
import com.student.user.entity.SysOperLog;
import com.student.user.mapper.SysOperLogMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Component
@RequiredArgsConstructor
public class OperLogAspect {

    private final SysOperLogMapper operLogMapper;

    @Pointcut("execution(* com.student..controller.*Controller.*(..))")
    public void controllerPointcut() {}

    @Around("controllerPointcut()")
    public Object logAround(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();

        String[] skipMethods = {"page", "getById", "screen", "stats", "activities", "list", "get"};
        for (String s : skipMethods) {
            if (methodName.startsWith(s)) return joinPoint.proceed();
        }

        Object result;
        try {
            result = joinPoint.proceed();
        } catch (Exception e) {
            recordLog(className, methodName, joinPoint, System.currentTimeMillis() - start, 0, e.getMessage());
            throw e;
        }
        recordLog(className, methodName, joinPoint, System.currentTimeMillis() - start, 1, null);
        return result;
    }

    private void recordLog(String className, String methodName, ProceedingJoinPoint joinPoint, long duration, int status, String errorMsg) {
        try {
            HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
            SysOperLog log = new SysOperLog();
            Long userId = 0L;
            String username = "";
            try {
                Object loginId = StpUtil.getLoginId();
                userId = Long.valueOf(loginId.toString());
                username = loginId.toString();
            } catch (Exception ignored) {}
            log.setUserId(userId);
            log.setUsername(username);
            log.setModule(className.replace("Controller", ""));
            String operMap = switch (methodName) {
                case "create" -> "新增";
                case "update" -> "编辑";
                case "delete" -> "删除";
                default -> methodName;
            };
            log.setOperation(operMap);
            log.setRequestMethod(request.getMethod());
            log.setRequestUrl(request.getRequestURI());
            log.setIp(request.getRemoteAddr());
            log.setDuration(duration);
            log.setStatus(status);
            log.setErrorMsg(errorMsg);
            operLogMapper.insert(log);
        } catch (Exception ignored) {}
    }
}
