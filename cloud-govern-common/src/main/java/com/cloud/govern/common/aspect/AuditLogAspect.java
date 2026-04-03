package com.cloud.govern.common.aspect;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.json.JSONUtil;
import com.cloud.govern.common.annotation.AuditLog;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/**
 * 审计日志切面
 * 注意：该切面仅负责采集日志数据，实际保存逻辑由各业务模块实现
 *
 * @author cloud-govern
 */
@Slf4j
@Aspect
@Component
public class AuditLogAspect {

    /**
     * 审计日志数据采集
     */
    @Around("@annotation(auditLog)")
    public Object around(ProceedingJoinPoint point, AuditLog auditLog) throws Throwable {
        long startTime = System.currentTimeMillis();
        int status = 1;
        String result = null;
        String errorMsg = null;

        try {
            Object proceed = point.proceed();
            
            // 保存返回结果
            if (auditLog.saveResult() && proceed != null) {
                result = JSONUtil.toJsonStr(proceed);
            }
            
            return proceed;
        } catch (Throwable e) {
            status = 0;
            errorMsg = e.getMessage();
            throw e;
        } finally {
            long duration = System.currentTimeMillis() - startTime;
            
            // 记录审计日志（仅打印到日志，实际持久化由业务模块处理）
            try {
                logAudit(point, auditLog, status, result, errorMsg, duration);
            } catch (Exception ex) {
                log.error("记录审计日志失败", ex);
            }
        }
    }

    private void logAudit(ProceedingJoinPoint point, AuditLog auditLog, 
                          int status, String result, String errorMsg, long duration) {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes == null) {
                return;
            }

            HttpServletRequest request = attributes.getRequest();
            MethodSignature signature = (MethodSignature) point.getSignature();
            Method method = signature.getMethod();

            String operation = auditLog.value().isEmpty() ? method.getName() : auditLog.value();
            String methodPath = request.getMethod() + " " + request.getRequestURI();
            String ip = getClientIp(request);

            // 获取用户信息
            Long userId = null;
            String username = null;
            try {
                if (StpUtil.isLogin()) {
                    userId = StpUtil.getLoginIdAsLong();
                }
            } catch (Exception ignored) {
            }

            // 获取请求参数
            String params = null;
            if (auditLog.saveParams()) {
                params = getRequestParams(point, request);
                if (params != null && params.length() > 2000) {
                    params = params.substring(0, 2000);
                }
            }

            // 处理返回结果
            if (result != null && result.length() > 2000) {
                result = result.substring(0, 2000);
            }

            // 打印审计日志（实际持久化由业务模块自行处理）
            log.info("[AUDIT] user={}({}) ip={} method={} operation={} status={} duration={}ms", 
                    username, userId, ip, methodPath, operation, status, duration);
                    
        } catch (Exception e) {
            log.error("记录审计日志异常", e);
        }
    }

    private String getRequestParams(ProceedingJoinPoint point, HttpServletRequest request) {
        try {
            Map<String, Object> params = new HashMap<>();
            
            // 获取URL参数
            Map<String, String[]> parameterMap = request.getParameterMap();
            if (!parameterMap.isEmpty()) {
                params.putAll(parameterMap);
            }

            // 获取Body参数
            Object[] args = point.getArgs();
            MethodSignature signature = (MethodSignature) point.getSignature();
            String[] paramNames = signature.getParameterNames();
            
            if (args != null && paramNames != null) {
                for (int i = 0; i < args.length; i++) {
                    Object arg = args[i];
                    if (arg != null && !isIgnoreType(arg.getClass())) {
                        params.put(paramNames[i], arg);
                    }
                }
            }

            return params.isEmpty() ? null : JSONUtil.toJsonStr(params);
        } catch (Exception e) {
            return null;
        }
    }

    private boolean isIgnoreType(Class<?> clazz) {
        return HttpServletRequest.class.isAssignableFrom(clazz)
                || clazz.getName().startsWith("org.springframework")
                || clazz.getName().startsWith("org.apache");
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 多个代理时，第一个IP为客户端真实IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

}
