package com.saas.permission.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.saas.permission.annotation.Log;
import com.saas.permission.entity.OperLog;
import com.saas.permission.service.OperLogService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.time.LocalDateTime;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class LogAspect {

    private final OperLogService operLogService;
    private final ObjectMapper objectMapper;

    @Around("@annotation(com.saas.permission.annotation.Log)")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        long start = System.currentTimeMillis();
        String status = "SUCCESS";
        String errorMsg = null;
        Object result;

        try {
            result = point.proceed();
            return result;
        } catch (Throwable e) {
            status = "FAIL";
            errorMsg = e.getClass().getSimpleName() + ": " + e.getMessage();
            throw e;
        } finally {
            long timeCost = System.currentTimeMillis() - start;
            try {
                saveLog(point, timeCost, status, errorMsg);
            } catch (Exception e) {
                log.error("记录操作日志失败: {}", e.getMessage(), e);
            }
        }
    }

    private void saveLog(ProceedingJoinPoint point, long timeCost, String status, String errorMsg) {
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();
        Log logAnno = method.getAnnotation(Log.class);

        OperLog operLog = new OperLog();

        // 操作人
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName())) {
            operLog.setUsername(auth.getName());
        }

        // 模块 & 操作
        operLog.setModule(logAnno.module());
        operLog.setOperation(logAnno.operation());

        // 方法
        operLog.setMethod(signature.getDeclaringTypeName() + "." + method.getName() + "()");

        // 参数（截断防止过长）
        Object[] args = point.getArgs();
        if (args != null && args.length > 0) {
            try {
                String json = objectMapper.writeValueAsString(args);
                if (json.length() > 2000) {
                    json = json.substring(0, 2000) + "...";
                }
                operLog.setParams(json);
            } catch (Exception e) {
                operLog.setParams("[序列化失败]");
            }
        }

        // IP
        try {
            ServletRequestAttributes attrs = (ServletRequestAttributes)
                    RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                HttpServletRequest request = attrs.getRequest();
                String ip = request.getHeader("X-Forwarded-For");
                if (ip == null || ip.isEmpty()) {
                    ip = request.getRemoteAddr();
                }
                operLog.setIp(ip);
            }
        } catch (Exception e) {
            operLog.setIp("unknown");
        }

        operLog.setTimeCost(timeCost);
        operLog.setStatus(status);
        operLog.setErrorMsg(errorMsg);
        operLog.setCreateTime(LocalDateTime.now());

        operLogService.save(operLog);
    }
}
