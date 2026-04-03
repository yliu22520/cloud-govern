package com.cloud.govern.monitor.service;

import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONUtil;
import com.cloud.govern.monitor.entity.SysAlertRule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 告警通知服务
 *
 * @author cloud-govern
 */
@Slf4j
@Service
public class AlertNotifyService {

    /**
     * 发送告警通知
     */
    public void sendNotification(SysAlertRule rule, String message) {
        String notifyType = rule.getNotifyType();
        
        switch (notifyType) {
            case "WEBHOOK":
                sendWebhookNotification(rule, message);
                break;
            case "EMAIL":
                // TODO: 实现邮件通知
                log.info("邮件通知暂未实现: {}", message);
                break;
            case "SMS":
                // TODO: 实现短信通知
                log.info("短信通知暂未实现: {}", message);
                break;
            default:
                log.warn("未知的通知类型: {}", notifyType);
        }
    }

    /**
     * 发送Webhook通知
     */
    private void sendWebhookNotification(SysAlertRule rule, String message) {
        try {
            // 解析通知配置
            Map<String, Object> notifyConfig = JSONUtil.toBean(rule.getNotifyConfig(), Map.class);
            String webhookUrl = (String) notifyConfig.get("url");
            
            if (webhookUrl == null || webhookUrl.isEmpty()) {
                log.error("Webhook URL未配置");
                return;
            }
            
            // 构建通知内容
            Map<String, Object> body = new HashMap<>();
            body.put("ruleName", rule.getRuleName());
            body.put("serviceName", rule.getServiceName());
            body.put("severity", rule.getSeverity());
            body.put("message", message);
            body.put("timestamp", System.currentTimeMillis());
            
            // 发送请求
            String response = HttpRequest.post(webhookUrl)
                    .header("Content-Type", "application/json")
                    .body(JSONUtil.toJsonStr(body))
                    .timeout(5000)
                    .execute()
                    .body();
            
            log.info("Webhook通知发送成功: {}", response);
        } catch (Exception e) {
            log.error("发送Webhook通知失败", e);
            throw new RuntimeException("发送Webhook通知失败: " + e.getMessage());
        }
    }

}
