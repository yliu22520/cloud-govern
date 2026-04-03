package com.cloud.govern.config.controller;

import com.cloud.govern.common.result.R;
import com.cloud.govern.config.dto.ConfigDTO;
import com.cloud.govern.config.dto.ConfigQueryDTO;
import com.cloud.govern.config.service.ConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 配置管理 Controller
 *
 * @author cloud-govern
 */
@Tag(name = "配置管理", description = "Nacos 配置管理相关接口")
@RestController
@RequestMapping("/config/config")
@RequiredArgsConstructor
public class ConfigController {

    private final ConfigService configService;

    @Operation(summary = "获取配置列表", description = "分页查询 Nacos 配置列表")
    @GetMapping("/list")
    public R<Object> list(ConfigQueryDTO query) {
        return R.ok(configService.getConfigList(query));
    }

    @Operation(summary = "获取配置详情", description = "根据 dataId、group 获取配置详情")
    @GetMapping("/detail")
    public R<Object> detail(
            @Parameter(description = "配置ID") @RequestParam String dataId,
            @Parameter(description = "分组") @RequestParam(defaultValue = "DEFAULT_GROUP") String group,
            @Parameter(description = "命名空间ID") @RequestParam(required = false) String tenant
    ) {
        return R.ok(configService.getConfigDetail(dataId, group, tenant));
    }

    @Operation(summary = "发布配置", description = "发布或更新配置")
    @PostMapping
    public R<Boolean> publishConfig(@Valid @RequestBody ConfigDTO configDTO) {
        boolean result = configService.publishConfig(configDTO);
        if (result) {
            return R.ok(true);
        }
        return R.fail("发布配置失败");
    }

    @Operation(summary = "删除配置", description = "根据 dataId、group 删除配置")
    @DeleteMapping
    public R<Boolean> deleteConfig(
            @Parameter(description = "配置ID") @RequestParam String dataId,
            @Parameter(description = "分组") @RequestParam(defaultValue = "DEFAULT_GROUP") String group,
            @Parameter(description = "命名空间ID") @RequestParam(required = false) String tenant
    ) {
        boolean result = configService.deleteConfig(dataId, group, tenant);
        if (result) {
            return R.ok(true);
        }
        return R.fail("删除配置失败");
    }

    @Operation(summary = "获取配置历史", description = "分页查询配置历史记录")
    @GetMapping("/history")
    public R<Object> history(
            @Parameter(description = "配置ID") @RequestParam String dataId,
            @Parameter(description = "分组") @RequestParam(defaultValue = "DEFAULT_GROUP") String group,
            @Parameter(description = "命名空间ID") @RequestParam(required = false) String tenant,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNo,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        return R.ok(configService.getConfigHistory(dataId, group, tenant, pageNo, pageSize));
    }

    @Operation(summary = "回滚配置", description = "将配置回滚到指定历史版本")
    @PostMapping("/rollback")
    public R<Boolean> rollbackConfig(
            @Parameter(description = "配置ID") @RequestParam String dataId,
            @Parameter(description = "分组") @RequestParam(defaultValue = "DEFAULT_GROUP") String group,
            @Parameter(description = "命名空间ID") @RequestParam(required = false) String tenant,
            @Parameter(description = "历史配置ID") @RequestParam String nid
    ) {
        boolean result = configService.rollbackConfig(dataId, group, tenant, nid);
        if (result) {
            return R.ok(true);
        }
        return R.fail("回滚配置失败");
    }

}
