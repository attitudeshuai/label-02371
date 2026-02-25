package com.hotel.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hotel.annotation.Log;
import com.hotel.entity.OperationLog;
import com.hotel.mapper.OperationLogMapper;
import com.hotel.util.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class LogAspect {

    private final OperationLogMapper operationLogMapper;
    private final ObjectMapper objectMapper;

    @Around("@annotation(com.hotel.annotation.Log)")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        long startTime = System.currentTimeMillis();
        Object result = point.proceed();
        long duration = System.currentTimeMillis() - startTime;

        try {
            saveLog(point, duration);
        } catch (Exception e) {
            log.error("保存操作日志失败", e);
        }

        return result;
    }

    private void saveLog(ProceedingJoinPoint point, long duration) {
        MethodSignature signature = (MethodSignature) point.getSignature();
        Log logAnnotation = signature.getMethod().getAnnotation(Log.class);

        OperationLog operationLog = new OperationLog();
        operationLog.setModule(logAnnotation.module());
        operationLog.setOperation(logAnnotation.operation());
        operationLog.setMethod(signature.getDeclaringTypeName() + "." + signature.getName());
        
        // 安全序列化参数，避免敏感信息和序列化异常
        try {
            String[] paramNames = signature.getParameterNames();
            Object[] args = point.getArgs();
            StringBuilder params = new StringBuilder("{");
            for (int i = 0; i < paramNames.length; i++) {
                if (i > 0) params.append(",");
                String paramName = paramNames[i];
                // 跳过敏感字段
                if ("password".equalsIgnoreCase(paramName)) {
                    params.append("\"").append(paramName).append("\":\"***\"");
                } else {
                    params.append("\"").append(paramName).append("\":\"").append(args[i]).append("\"");
                }
            }
            params.append("}");
            operationLog.setParams(params.toString());
        } catch (Exception e) {
            operationLog.setParams("{}");
        }
        
        operationLog.setDuration((int) duration);

        if (UserContext.getUser() != null) {
            operationLog.setUserId(UserContext.getUserId());
            operationLog.setUsername(UserContext.getUsername());
        } else {
            // 对于注册操作，从参数中提取用户名
            if ("用户注册".equals(logAnnotation.operation())) {
                String[] paramNames = signature.getParameterNames();
                Object[] args = point.getArgs();
                for (int i = 0; i < paramNames.length; i++) {
                    if (args[i] != null && args[i].getClass().getSimpleName().contains("RegisterRequest")) {
                        try {
                            Object usernameValue = args[i].getClass().getMethod("getUsername").invoke(args[i]);
                            if (usernameValue != null) {
                                operationLog.setUsername(usernameValue.toString());
                            }
                        } catch (Exception e) {
                            log.debug("获取注册用户名失败", e);
                        }
                        break;
                    }
                }
            }
        }

        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            operationLog.setIp(getIpAddress(request));
        }

        operationLogMapper.insert(operationLog);
    }

    private String getIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
