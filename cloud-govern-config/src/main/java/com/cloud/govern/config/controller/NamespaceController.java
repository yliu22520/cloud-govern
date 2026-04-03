package com.cloud.govern.config.controller;

import com.cloud.govern.common.result.R;
import com.cloud.govern.config.dto.NamespaceDTO;
import com.cloud.govern.config.service.NamespaceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 命名空间管理 Controller
 *
 * @author cloud-govern
 */
@Tag(name = "命名空间管理", description = "Nacos 命名空间管理相关接口")
@RestController
@RequestMapping("/config/namespace")
@RequiredArgsConstructor
public class NamespaceController {

    private final NamespaceService namespaceService;

    @Operation(summary = "获取命名空间列表", description = "查询所有命名空间")
    @GetMapping("/list")
    public R<Object> list() {
        return R.ok(namespaceService.getNamespaceList());
    }

    @Operation(summary = "创建命名空间", description = "创建新的命名空间")
    @PostMapping
    public R<Boolean> createNamespace(@Valid @RequestBody NamespaceDTO namespaceDTO) {
        boolean result = namespaceService.createNamespace(namespaceDTO);
        if (result) {
            return R.ok(true);
        }
        return R.fail("创建命名空间失败");
    }

    @Operation(summary = "删除命名空间", description = "根据命名空间ID删除命名空间")
    @DeleteMapping("/{namespaceId}")
    public R<Boolean> deleteNamespace(
            @Parameter(description = "命名空间ID") @PathVariable String namespaceId
    ) {
        boolean result = namespaceService.deleteNamespace(namespaceId);
        if (result) {
            return R.ok(true);
        }
        return R.fail("删除命名空间失败");
    }

}
