package com.example.usermanagement.aspect;

import com.example.usermanagement.annotation.AuditLog;
import com.example.usermanagement.entity.AuditLogRecord;
import com.example.usermanagement.service.AuditLogService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.Map;

@Aspect
@Component
public class AuditLogAspect {

    private static final Logger log = LoggerFactory.getLogger(AuditLogAspect.class);

    private final AuditLogService auditLogService;
    private final ObjectMapper objectMapper;

    public AuditLogAspect(AuditLogService auditLogService, ObjectMapper objectMapper) {
        this.auditLogService = auditLogService;
        this.objectMapper = objectMapper;
    }

    @Around("@annotation(com.example.usermanagement.annotation.AuditLog)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        AuditLog auditLogAnnotation = method.getAnnotation(AuditLog.class);

        String operationType = auditLogAnnotation.value();
        if (operationType.isEmpty()) {
            operationType = method.getName();
        }

        HttpServletRequest request = getRequest();
        String ipAddress = getClientIpAddress(request);
        String requestUrl = request != null ? request.getRequestURI() : "";
        String methodName = signature.getDeclaringTypeName() + "." + signature.getName();

        String requestParams = extractParams(joinPoint);

        boolean success = true;
        String errorMessage = null;

        try {
            return joinPoint.proceed();
        } catch (Throwable e) {
            success = false;
            errorMessage = e.getMessage();
            throw e;
        } finally {
            try {
                AuditLogRecord record = new AuditLogRecord();
                record.setOperationType(operationType);
                record.setOperationTime(LocalDateTime.now());
                record.setIpAddress(ipAddress);
                record.setRequestParams(requestParams);
                record.setResult(success ? "SUCCESS" : "FAIL");
                record.setErrorMessage(errorMessage);
                record.setMethodName(methodName);
                record.setRequestUrl(requestUrl);

                String username = extractUsername(joinPoint);
                record.setOperatorUsername(username);

                auditLogService.saveAsync(record);
            } catch (Exception e) {
                log.error("审计日志写入失败，不影响主业务流程", e);
            }
        }
    }

    private HttpServletRequest getRequest() {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes != null ? attributes.getRequest() : null;
    }

    private String getClientIpAddress(HttpServletRequest request) {
        if (request == null) {
            return "unknown";
        }

        String ip = request.getHeader("X-Forwarded-For");
        if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
            int commaIndex = ip.indexOf(',');
            if (commaIndex > 0) {
                ip = ip.substring(0, commaIndex);
            }
            return ip.trim();
        }

        ip = request.getHeader("Proxy-Client-IP");
        if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
            return ip;
        }

        ip = request.getHeader("WL-Proxy-Client-IP");
        if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
            return ip;
        }

        ip = request.getHeader("HTTP_CLIENT_IP");
        if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
            return ip;
        }

        ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
            return ip;
        }

        return request.getRemoteAddr();
    }

    private String extractParams(ProceedingJoinPoint joinPoint) {
        try {
            Object[] args = joinPoint.getArgs();
            if (args == null || args.length == 0) {
                return "";
            }
            String json = objectMapper.writeValueAsString(args);
            if (json.length() > 2000) {
                json = json.substring(0, 2000);
            }
            return json;
        } catch (Exception e) {
            log.warn("序列化请求参数失败", e);
            return "";
        }
    }

    private String extractUsername(ProceedingJoinPoint joinPoint) {
        try {
            Object[] args = joinPoint.getArgs();
            for (Object arg : args) {
                if (arg == null) continue;
                try {
                    Map<String, Object> map = objectMapper.convertValue(arg,
                            objectMapper.getTypeFactory().constructParametricType(
                                    Map.class, String.class, Object.class));
                    Object username = map.get("username");
                    if (username != null) {
                        return username.toString();
                    }
                } catch (Exception ignored) {
                }
            }
        } catch (Exception ignored) {
        }
        return "anonymous";
    }
}
