package com.cloud.govern.monitor.controller;

import com.cloud.govern.common.result.PageResult;
import com.cloud.govern.common.result.R;
import com.cloud.govern.monitor.entity.SysAlertRecord;
import com.cloud.govern.monitor.service.AlertRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 告警记录 Controller
 *
 * @author cloud-govern
 */
@Tag(name = "告警记录管理")
@RestController
@RequestMapping("/monitor/alert-record")
@RequiredArgsConstructor
public class AlertRecordController {

    private final AlertRecordService alertRecordService;

    /**
     * 告警记录列表
     */
    @Operation(summary = "告警记录列表")
    @GetMapping("/list")
    public R<PageResult<SysAlertRecord>> list(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "服务名称") @RequestParam(required = false) String serviceName,
            @Parameter(description = "告警级别") @RequestParam(required = false) String severity) {
        return R.ok(alertRecordService.list(pageNum, pageSize, serviceName, severity));
    }

    /**
     * 获取最近的告警记录
     */
    @Operation(summary = "获取最近的告警记录")
    @GetMapping("/recent")
    public R<List<SysAlertRecord>> getRecentRecords(
            @Parameter(description = "数量") @RequestParam(defaultValue = "10") Integer limit) {
        return R.ok(alertRecordService.getRecentRecords(limit));
    }

    /**
     * 告警记录详情
     */
    @Operation(summary = "告警记录详情")
    @GetMapping("/{id}")
    public R<SysAlertRecord> getById(@Parameter(description = "记录ID") @PathVariable Long id) {
        SysAlertRecord record = alertRecordService.getById(id);
        if (record == null) {
            return R.fail("告警记录不存在");
        }
        return R.ok(record);
    }

}
