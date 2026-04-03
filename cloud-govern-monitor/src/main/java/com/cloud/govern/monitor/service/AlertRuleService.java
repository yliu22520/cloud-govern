package com.cloud.govern.monitor.service;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cloud.govern.common.result.PageResult;
import com.cloud.govern.common.utils.PageUtils;
import com.cloud.govern.monitor.entity.SysAlertRule;
import com.cloud.govern.monitor.mapper.SysAlertRuleMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 告警规则 Service
 *
 * @author cloud-govern
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AlertRuleService {

    private final SysAlertRuleMapper alertRuleMapper;

    /**
     * 分页查询告警规则列表
     */
    public PageResult<SysAlertRule> list(Integer pageNum, Integer pageSize, String ruleName) {
        Page<SysAlertRule> page = PageUtils.buildPage(pageNum, pageSize);
        LambdaQueryWrapper<SysAlertRule> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(ruleName != null && !ruleName.isEmpty(), SysAlertRule::getRuleName, ruleName);
        wrapper.orderByDesc(SysAlertRule::getCreateTime);

        Page<SysAlertRule> result = alertRuleMapper.selectPage(page, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    /**
     * 获取所有启用的告警规则
     */
    public List<SysAlertRule> listEnabled() {
        LambdaQueryWrapper<SysAlertRule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysAlertRule::getStatus, 1);
        return alertRuleMapper.selectList(wrapper);
    }

    /**
     * 获取告警规则详情
     */
    public SysAlertRule getById(Long id) {
        return alertRuleMapper.selectById(id);
    }

    /**
     * 创建告警规则
     */
    public Long create(SysAlertRule rule) {
        rule.setId(IdUtil.getSnowflakeNextId());
        rule.setCreateTime(new Date());
        rule.setUpdateTime(new Date());
        rule.setStatus(rule.getStatus() != null ? rule.getStatus() : 1);
        alertRuleMapper.insert(rule);
        return rule.getId();
    }

    /**
     * 更新告警规则
     */
    public boolean update(SysAlertRule rule) {
        rule.setUpdateTime(new Date());
        return alertRuleMapper.updateById(rule) > 0;
    }

    /**
     * 删除告警规则
     */
    public boolean delete(Long id) {
        return alertRuleMapper.deleteById(id) > 0;
    }

    /**
     * 启用/禁用告警规则
     */
    public boolean updateStatus(Long id, Integer status) {
        SysAlertRule rule = new SysAlertRule();
        rule.setId(id);
        rule.setStatus(status);
        rule.setUpdateTime(new Date());
        return alertRuleMapper.updateById(rule) > 0;
    }

}
