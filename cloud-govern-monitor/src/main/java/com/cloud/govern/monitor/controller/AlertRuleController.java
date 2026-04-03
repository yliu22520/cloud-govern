package com.cloud.govern.monitor.controller;

import com.cloud.govern.common.result.PageResult;
import com.cloud.govern.common.result.R;
import com.cloud.govern.monitor.entity.SysAlertRule;
import com.cloud.govern.monitor.service.AlertRuleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 告警规则 Controller
 *
 * @author cloud-govern
 */
@Tag(name = "告警规则管理")
@RestController
@RequestMapping("/monitor/alert-rule")
@RequiredArgsConstructor
public class AlertRuleController {

    private final AlertRuleService alertRuleService;

    /**
     * 告警规则列表
     */
    @Operation(summary = "告警规则列表")
    @GetMapping("/list")
    public R<PageResult<SysAlertRule>> list(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "规则名称") @RequestParam(required = false) String ruleName) {
        return R.ok(alertRuleService.list(pageNum, pageSize, ruleName));
    }

    /**
     * 获取所有启用的告警规则
     */
    @Operation(summary = "获取所有启用的告警规则")
    @GetMapping("/enabled")
    public R<List<SysAlertRule>> listEnabled() {
        return R.ok(alertRuleService.listEnabled());
    }

    /**
     * 告警规则详情
     */
    @Operation(summary = "告警规则详情")
    @GetMapping("/{id}")
    public R<SysAlertRule> getById(@Parameter(description = "规则ID") @PathVariable Long id) {
        SysAlertRule rule = alertRuleService.getById(id);
        if (rule == null) {
            return R.fail("告警规则不存在");
        }
        return R.ok(rule);
    }

    /**
     * 创建告警规则
     */
    @Operation(summary = "创建告警规则")
    @PostMapping
    public R<Long> create(@Valid @RequestBody SysAlertRule rule) {
        Long id = alertRuleService.create(rule);
        return R.ok(id);
    }

    /**
     * 更新告警规则
     */
    @Operation(summary = "更新告警规则")
    @PutMapping
    public R<Boolean> update(@Valid @RequestBody SysAlertRule rule) {
        boolean result = alertRuleService.update(rule);
        return result ? R.ok(true) : R.fail("更新告警规则失败");
    }

    /**
     * 删除告警规则
     */
    @Operation(summary = "删除告警规则")
    @DeleteMapping("/{id}")
    public R<Boolean> delete(@Parameter(description = "规则ID") @PathVariable Long id) {
        boolean result = alertRuleService.delete(id);
        return result ? R.ok(true) : R.fail("删除告警规则失败");
    }

    /**
     * 启用告警规则
     */
    @Operation(summary = "启用告警规则")
    @PutMapping("/{id}/enable")
    public R<Boolean> enable(@Parameter(description = "规则ID") @PathVariable Long id) {
        boolean result = alertRuleService.updateStatus(id, 1);
        return result ? R.ok(true) : R.fail("启用告警规则失败");
    }

    /**
     * 禁用告警规则
     */
    @Operation(summary = "禁用告警规则")
    @PutMapping("/{id}/disable")
    public R<Boolean> disable(@Parameter(description = "规则ID") @PathVariable Long id) {
        boolean result = alertRuleService.updateStatus(id, 0);
        return result ? R.ok(true) : R.fail("禁用告警规则失败");
    }

}
