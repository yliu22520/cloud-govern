package com.cloud.govern.system.controller;

import com.cloud.govern.common.result.PageResult;
import com.cloud.govern.common.result.R;
import com.cloud.govern.system.dto.AuditLogQueryDTO;
import com.cloud.govern.system.dto.AuditLogVO;
import com.cloud.govern.system.service.SysAuditLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 审计日志控制器
 *
 * @author cloud-govern
 */
@Tag(name = "审计日志")
@RestController
@RequestMapping("/system/audit-log")
@RequiredArgsConstructor
public class SysAuditLogController {

    private final SysAuditLogService sysAuditLogService;

    /**
     * 审计日志列表
     */
    @Operation(summary = "审计日志列表")
    @GetMapping("/list")
    public R<PageResult<AuditLogVO>> list(AuditLogQueryDTO query) {
        return R.ok(sysAuditLogService.list(query));
    }

    /**
     * 审计日志详情
     */
    @Operation(summary = "审计日志详情")
    @GetMapping("/{id}")
    public R<AuditLogVO> getById(@Parameter(description = "日志ID") @PathVariable Long id) {
        return R.ok(sysAuditLogService.getById(id));
    }

}
