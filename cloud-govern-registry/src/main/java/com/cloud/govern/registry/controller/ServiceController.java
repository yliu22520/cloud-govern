package com.cloud.govern.registry.controller;

import com.cloud.govern.common.result.R;
import com.cloud.govern.registry.dto.ServiceQueryDTO;
import com.cloud.govern.registry.service.ServiceService;
import com.cloud.govern.registry.vo.ServiceListVO;
import com.cloud.govern.registry.vo.ServiceVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 服务管理 Controller
 *
 * @author cloud-govern
 */
@Tag(name = "服务管理", description = "服务注册列表和详情管理")
@RestController
@RequestMapping("/registry/service")
@RequiredArgsConstructor
public class ServiceController {

    private final ServiceService serviceService;

    @Operation(summary = "获取服务列表", description = "分页查询 Nacos 注册的服务列表")
    @GetMapping("/list")
    public R<ServiceListVO> list(ServiceQueryDTO query) {
        return R.ok(serviceService.getServiceList(query));
    }

    @Operation(summary = "获取服务详情", description = "根据服务名获取服务详情信息")
    @GetMapping("/{serviceName}")
    public R<ServiceVO> detail(
            @Parameter(description = "服务名") @PathVariable String serviceName,
            @Parameter(description = "分组名") @RequestParam(defaultValue = "DEFAULT_GROUP") String groupName
    ) {
        ServiceVO vo = serviceService.getServiceDetail(serviceName, groupName);
        if (vo == null) {
            return R.fail("服务不存在");
        }
        return R.ok(vo);
    }

}
