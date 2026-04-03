package com.cloud.govern.system.controller;

import com.cloud.govern.common.annotation.AuditLog;
import com.cloud.govern.common.result.PageResult;
import com.cloud.govern.common.result.R;
import com.cloud.govern.system.dto.GatewayRouteDTO;
import com.cloud.govern.system.dto.GatewayRouteVO;
import com.cloud.govern.system.service.SysGatewayRouteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 网关路由 Controller
 *
 * @author cloud-govern
 */
@Tag(name = "网关路由管理")
@RestController
@RequestMapping("/system/gateway-route")
@RequiredArgsConstructor
public class SysGatewayRouteController {

    private final SysGatewayRouteService gatewayRouteService;

    /**
     * 路由列表
     */
    @Operation(summary = "路由列表")
    @GetMapping("/list")
    public R<PageResult<GatewayRouteVO>> list(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "路由名称") @RequestParam(required = false) String routeName) {
        return R.ok(gatewayRouteService.list(pageNum, pageSize, routeName));
    }

    /**
     * 获取所有启用的路由
     */
    @Operation(summary = "获取所有启用的路由")
    @GetMapping("/enabled")
    public R<List<GatewayRouteVO>> listEnabled() {
        return R.ok(gatewayRouteService.listEnabled());
    }

    /**
     * 路由详情
     */
    @Operation(summary = "路由详情")
    @GetMapping("/{id}")
    public R<GatewayRouteVO> getById(@Parameter(description = "路由ID") @PathVariable String id) {
        GatewayRouteVO vo = gatewayRouteService.getById(id);
        if (vo == null) {
            return R.fail("路由不存在");
        }
        return R.ok(vo);
    }

    /**
     * 创建路由
     */
    @Operation(summary = "创建路由")
    @AuditLog("创建网关路由")
    @PostMapping
    public R<String> create(@Valid @RequestBody GatewayRouteDTO dto) {
        String id = gatewayRouteService.create(dto);
        return R.ok(id);
    }

    /**
     * 更新路由
     */
    @Operation(summary = "更新路由")
    @AuditLog("更新网关路由")
    @PutMapping
    public R<Boolean> update(@Valid @RequestBody GatewayRouteDTO dto) {
        boolean result = gatewayRouteService.update(dto);
        return result ? R.ok(true) : R.fail("更新路由失败");
    }

    /**
     * 删除路由
     */
    @Operation(summary = "删除路由")
    @AuditLog("删除网关路由")
    @DeleteMapping("/{id}")
    public R<Boolean> delete(@Parameter(description = "路由ID") @PathVariable String id) {
        boolean result = gatewayRouteService.delete(id);
        return result ? R.ok(true) : R.fail("删除路由失败");
    }

    /**
     * 启用路由
     */
    @Operation(summary = "启用路由")
    @AuditLog("启用网关路由")
    @PutMapping("/{id}/enable")
    public R<Boolean> enable(@Parameter(description = "路由ID") @PathVariable String id) {
        boolean result = gatewayRouteService.updateStatus(id, 1);
        return result ? R.ok(true) : R.fail("启用路由失败");
    }

    /**
     * 禁用路由
     */
    @Operation(summary = "禁用路由")
    @AuditLog("禁用网关路由")
    @PutMapping("/{id}/disable")
    public R<Boolean> disable(@Parameter(description = "路由ID") @PathVariable String id) {
        boolean result = gatewayRouteService.updateStatus(id, 0);
        return result ? R.ok(true) : R.fail("禁用路由失败");
    }

}
