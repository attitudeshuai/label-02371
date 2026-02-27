package com.hotel.aspect;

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

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class LogAspect {

    private final OperationLogMapper operationLogMapper;
    
    // 敏感字段名集合（不区分大小写）
    private static final Set<String> SENSITIVE_FIELDS = new HashSet<>(Arrays.asList(
        "password", "pwd", "secret", "token", "credential", "credentials"
    ));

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
        
        // 安全序列化参数，脱敏敏感信息
        operationLog.setParams(buildSafeParams(signature.getParameterNames(), point.getArgs()));
        operationLog.setDuration((int) duration);

        if (UserContext.getUser() != null) {
            operationLog.setUserId(UserContext.getUserId());
            operationLog.setUsername(UserContext.getUsername());
        } else {
            // 对于注册操作，从参数中提取用户名
            if ("用户注册".equals(logAnnotation.operation())) {
                extractUsernameFromArgs(point.getArgs(), operationLog);
            }
        }

        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            operationLog.setIp(getIpAddress(request));
        }

        operationLogMapper.insert(operationLog);
    }
    
    /**
     * 构建安全的参数字符串，对敏感字段进行脱敏
     */
    private String buildSafeParams(String[] paramNames, Object[] args) {
        try {
            StringBuilder params = new StringBuilder("{");
            for (int i = 0; i < paramNames.length; i++) {
                if (i > 0) params.append(",");
                String paramName = paramNames[i];
                Object arg = args[i];
                
                // 参数名本身是敏感字段
                if (isSensitiveField(paramName)) {
                    params.append("\"").append(paramName).append("\":\"***\"");
                } else if (arg == null) {
                    params.append("\"").append(paramName).append("\":null");
                } else if (isPrimitiveOrWrapper(arg.getClass())) {
                    // 基本类型直接输出
                    params.append("\"").append(paramName).append("\":\"").append(arg).append("\"");
                } else {
                    // 复杂对象，提取非敏感字段
                    params.append("\"").append(paramName).append("\":").append(safeObjectToString(arg));
                }
            }
            params.append("}");
            return params.toString();
        } catch (Exception e) {
            return "{}";
        }
    }
    
    /**
     * 安全地将对象转为字符串，脱敏敏感字段
     */
    private String safeObjectToString(Object obj) {
        if (obj == null) return "null";
        
        try {
            StringBuilder sb = new StringBuilder("{");
            Field[] fields = obj.getClass().getDeclaredFields();
            boolean first = true;
            
            for (Field field : fields) {
                // 跳过敏感字段
                if (isSensitiveField(field.getName())) {
                    continue;
                }
                
                field.setAccessible(true);
                Object value = field.get(obj);
                
                if (!first) sb.append(",");
                first = false;
                
                sb.append("\"").append(field.getName()).append("\":");
                if (value == null) {
                    sb.append("null");
                } else if (value instanceof String) {
                    sb.append("\"").append(value).append("\"");
                } else {
                    sb.append("\"").append(value).append("\"");
                }
            }
            sb.append("}");
            return sb.toString();
        } catch (Exception e) {
            return "\"[object]\"";
        }
    }
    
    /**
     * 判断字段名是否为敏感字段
     */
    private boolean isSensitiveField(String fieldName) {
        if (fieldName == null) return false;
        return SENSITIVE_FIELDS.contains(fieldName.toLowerCase());
    }
    
    /**
     * 判断是否为基本类型或包装类
     */
    private boolean isPrimitiveOrWrapper(Class<?> clazz) {
        return clazz.isPrimitive() 
            || clazz == String.class
            || clazz == Integer.class 
            || clazz == Long.class 
            || clazz == Double.class 
            || clazz == Float.class 
            || clazz == Boolean.class
            || clazz == Byte.class
            || clazz == Short.class
            || clazz == Character.class;
    }
    
    /**
     * 从参数中提取用户名（用于注册操作）
     */
    private void extractUsernameFromArgs(Object[] args, OperationLog operationLog) {
        for (Object arg : args) {
            if (arg != null && arg.getClass().getSimpleName().contains("RegisterRequest")) {
                try {
                    Object usernameValue = arg.getClass().getMethod("getUsername").invoke(arg);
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
