package com.cloud.govern.registry.controller;

import com.cloud.govern.common.result.R;
import com.cloud.govern.registry.dto.InstanceUpdateDTO;
import com.cloud.govern.registry.service.InstanceService;
import com.cloud.govern.registry.vo.InstanceListVO;
import com.cloud.govern.registry.vo.InstanceVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 实例管理 Controller
 *
 * @author cloud-govern
 */
@Tag(name = "实例管理", description = "服务实例的上下线、权重和元数据管理")
@RestController
@RequestMapping("/registry/instance")
@RequiredArgsConstructor
public class InstanceController {

    private final InstanceService instanceService;

    @Operation(summary = "获取实例列表", description = "获取指定服务的所有实例列表")
    @GetMapping("/list")
    public R<InstanceListVO> list(
            @Parameter(description = "服务名") @RequestParam String serviceName,
            @Parameter(description = "分组名") @RequestParam(defaultValue = "DEFAULT_GROUP") String groupName,
            @Parameter(description = "集群名") @RequestParam(required = false) String clusters,
            @Parameter(description = "是否只返回健康实例") @RequestParam(defaultValue = "false") boolean healthyOnly
    ) {
        InstanceListVO vo = instanceService.getInstanceList(serviceName, groupName, clusters, healthyOnly);
        if (vo == null) {
            return R.fail("获取实例列表失败");
        }
        return R.ok(vo);
    }

    @Operation(summary = "获取实例详情", description = "获取指定实例的详细信息")
    @GetMapping("/detail")
    public R<InstanceVO> detail(
            @Parameter(description = "服务名") @RequestParam String serviceName,
            @Parameter(description = "分组名") @RequestParam(defaultValue = "DEFAULT_GROUP") String groupName,
            @Parameter(description = "实例IP") @RequestParam String ip,
            @Parameter(description = "实例端口") @RequestParam Integer port,
            @Parameter(description = "集群名") @RequestParam(required = false) String cluster
    ) {
        InstanceVO vo = instanceService.getInstanceDetail(serviceName, groupName, ip, port, cluster);
        if (vo == null) {
            return R.fail("实例不存在");
        }
        return R.ok(vo);
    }

    @Operation(summary = "更新实例", description = "更新实例的权重、启用状态或元数据")
    @PutMapping
    public R<Void> update(@RequestBody InstanceUpdateDTO dto) {
        boolean success = instanceService.updateInstance(dto);
        if (!success) {
            return R.fail("更新实例失败");
        }
        return R.ok();
    }

    @Operation(summary = "上线实例", description = "将指定实例上线")
    @PostMapping("/online")
    public R<Void> online(
            @Parameter(description = "服务名") @RequestParam String serviceName,
            @Parameter(description = "分组名") @RequestParam(defaultValue = "DEFAULT_GROUP") String groupName,
            @Parameter(description = "实例IP") @RequestParam String ip,
            @Parameter(description = "实例端口") @RequestParam Integer port,
            @Parameter(description = "集群名") @RequestParam(required = false) String cluster
    ) {
        boolean success = instanceService.onlineInstance(serviceName, groupName, ip, port, cluster);
        if (!success) {
            return R.fail("上线实例失败");
        }
        return R.ok();
    }

    @Operation(summary = "下线实例", description = "将指定实例下线")
    @PostMapping("/offline")
    public R<Void> offline(
            @Parameter(description = "服务名") @RequestParam String serviceName,
            @Parameter(description = "分组名") @RequestParam(defaultValue = "DEFAULT_GROUP") String groupName,
            @Parameter(description = "实例IP") @RequestParam String ip,
            @Parameter(description = "实例端口") @RequestParam Integer port,
            @Parameter(description = "集群名") @RequestParam(required = false) String cluster
    ) {
        boolean success = instanceService.offlineInstance(serviceName, groupName, ip, port, cluster);
        if (!success) {
            return R.fail("下线实例失败");
        }
        return R.ok();
    }

    @Operation(summary = "修改实例权重", description = "修改指定实例的权重")
    @PutMapping("/weight")
    public R<Void> updateWeight(
            @Parameter(description = "服务名") @RequestParam String serviceName,
            @Parameter(description = "分组名") @RequestParam(defaultValue = "DEFAULT_GROUP") String groupName,
            @Parameter(description = "实例IP") @RequestParam String ip,
            @Parameter(description = "实例端口") @RequestParam Integer port,
            @Parameter(description = "集群名") @RequestParam(required = false) String cluster,
            @Parameter(description = "权重(0.01-10000)") @RequestParam Double weight
    ) {
        if (weight < 0.01 || weight > 10000) {
            return R.fail("权重范围必须在 0.01-10000 之间");
        }
        boolean success = instanceService.updateInstanceWeight(serviceName, groupName, ip, port, cluster, weight);
        if (!success) {
            return R.fail("修改权重失败");
        }
        return R.ok();
    }

}
