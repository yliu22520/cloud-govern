package com.cloud.govern.monitor.engine;

import cn.hutool.json.JSONUtil;
import com.cloud.govern.monitor.entity.SysAlertRule;
import com.cloud.govern.monitor.entity.SysAlertRecord;
import com.cloud.govern.monitor.mapper.SysAlertRecordMapper;
import com.cloud.govern.monitor.mapper.SysAlertRuleMapper;
import com.cloud.govern.monitor.service.AlertNotifyService;
import com.cloud.govern.monitor.service.ServiceHealthService;
import com.cloud.govern.monitor.vo.ServiceHealthVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 告警引擎
 * 负责定时检查告警规则并触发告警
 *
 * @author cloud-govern
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AlertEngine {

    private final SysAlertRuleMapper alertRuleMapper;
    private final SysAlertRecordMapper alertRecordMapper;
    private final ServiceHealthService serviceHealthService;
    private final AlertNotifyService alertNotifyService;

    /**
     * 每30秒执行一次告警检查
     */
    @Scheduled(fixedRate = 30000)
    public void checkAlerts() {
        log.debug("开始执行告警检查...");
        
        // 获取所有启用的告警规则
        List<SysAlertRule> rules = alertRuleMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysAlertRule>()
                .eq(SysAlertRule::getStatus, 1)
        );
        
        for (SysAlertRule rule : rules) {
            try {
                checkRule(rule);
            } catch (Exception e) {
                log.error("检查告警规则失败: {}", rule.getRuleName(), e);
            }
        }
        
        log.debug("告警检查完成，共检查 {} 条规则", rules.size());
    }

    /**
     * 检查单个告警规则
     */
    private void checkRule(SysAlertRule rule) {
        String alertType = rule.getAlertType();
        
        boolean shouldAlert = false;
        String alertMessage = "";
        
        switch (alertType) {
            case "HEALTH":
                // 健康检查告警
                ServiceHealthVO health = serviceHealthService.getServiceHealth(rule.getServiceName());
                if (health != null && "DOWN".equals(health.getStatus())) {
                    shouldAlert = true;
                    alertMessage = String.format("服务 %s 不健康，状态: %s", 
                        rule.getServiceName(), health.getStatus());
                }
                break;
                
            case "INSTANCE_COUNT":
                // 实例数量告警
                ServiceHealthVO instanceHealth = serviceHealthService.getServiceHealth(rule.getServiceName());
                if (instanceHealth != null) {
                    Map<String, Object> condition = JSONUtil.toBean(rule.getCondition(), Map.class);
                    int minInstances = Integer.parseInt(condition.get("minInstances").toString());
                    if (instanceHealth.getHealthyInstances() < minInstances) {
                        shouldAlert = true;
                        alertMessage = String.format("服务 %s 健康实例数不足，当前: %d，最小要求: %d",
                            rule.getServiceName(), instanceHealth.getHealthyInstances(), minInstances);
                    }
                }
                break;
                
            case "HEALTH_RATE":
                // 健康率告警
                ServiceHealthVO rateHealth = serviceHealthService.getServiceHealth(rule.getServiceName());
                if (rateHealth != null) {
                    Map<String, Object> rateCondition = JSONUtil.toBean(rule.getCondition(), Map.class);
                    double minRate = Double.parseDouble(rateCondition.get("minRate").toString());
                    rateHealth.setHealthRate();
                    if (rateHealth.getHealthRate() < minRate) {
                        shouldAlert = true;
                        alertMessage = String.format("服务 %s 健康率不足，当前: %.2f%%，最小要求: %.2f%%",
                            rule.getServiceName(), rateHealth.getHealthRate(), minRate);
                    }
                }
                break;
                
            default:
                log.warn("未知的告警类型: {}", alertType);
                return;
        }
        
        // 触发告警
        if (shouldAlert) {
            triggerAlert(rule, alertMessage);
        }
    }

    /**
     * 触发告警
     */
    private void triggerAlert(SysAlertRule rule, String message) {
        // 检查是否在告警静默期内（避免重复告警）
        if (isInSilencePeriod(rule.getId())) {
            log.debug("告警规则 {} 在静默期内，跳过", rule.getRuleName());
            return;
        }
        
        // 创建告警记录
        SysAlertRecord record = new SysAlertRecord();
        record.setRuleId(rule.getId());
        record.setRuleName(rule.getRuleName());
        record.setServiceName(rule.getServiceName());
        record.setAlertType(rule.getAlertType());
        record.setSeverity(rule.getSeverity());
        record.setMessage(message);
        record.setStatus("PENDING");
        record.setCreateTime(new Date());
        
        alertRecordMapper.insert(record);
        
        // 发送告警通知
        try {
            alertNotifyService.sendNotification(rule, message);
            record.setStatus("SENT");
            record.setNotifyTime(new Date());
        } catch (Exception e) {
            log.error("发送告警通知失败", e);
            record.setStatus("FAILED");
            record.setErrorMsg(e.getMessage());
        }
        
        alertRecordMapper.updateById(record);
        
        log.info("告警触发: {} - {}", rule.getRuleName(), message);
    }

    /**
     * 检查是否在告警静默期内
     * 默认静默期为5分钟
     */
    private boolean isInSilencePeriod(Long ruleId) {
        Date silenceStart = new Date(System.currentTimeMillis() - 5 * 60 * 1000);
        
        Long count = alertRecordMapper.selectCount(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysAlertRecord>()
                .eq(SysAlertRecord::getRuleId, ruleId)
                .ge(SysAlertRecord::getCreateTime, silenceStart)
        );
        
        return count != null && count > 0;
    }

}
