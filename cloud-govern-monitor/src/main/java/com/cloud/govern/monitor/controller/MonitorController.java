package com.cloud.govern.monitor.controller;

import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.cloud.govern.common.result.R;
import com.cloud.govern.monitor.service.ServiceHealthService;
import com.cloud.govern.monitor.vo.ServiceHealthVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 监控 Controller
 *
 * @author cloud-govern
 */
@Slf4j
@Tag(name = "监控管理")
@RestController
@RequestMapping("/monitor")
@RequiredArgsConstructor
public class MonitorController {

    private final ServiceHealthService serviceHealthService;

    /**
     * 获取所有服务健康状态
     */
    @Operation(summary = "获取所有服务健康状态")
    @GetMapping("/health")
    public R<List<ServiceHealthVO>> getHealthStatus() {
        return R.ok(serviceHealthService.getAllServiceHealth());
    }

    /**
     * 获取指定服务健康状态
     */
    @Operation(summary = "获取指定服务健康状态")
    @GetMapping("/health/{serviceName}")
    public R<ServiceHealthVO> getServiceHealth(@PathVariable String serviceName) {
        ServiceHealthVO vo = serviceHealthService.getServiceHealth(serviceName);
        if (vo == null) {
            return R.fail("服务不存在");
        }
        return R.ok(vo);
    }

    /**
     * 获取服务指标
     */
    @Operation(summary = "获取服务指标")
    @GetMapping("/metrics/{serviceName}")
    public R<Map<String, Object>> getServiceMetrics(
            @PathVariable String serviceName,
            @RequestParam(defaultValue = "8080") Integer port) {
        try {
            String url = "http://" + serviceName + ":" + port + "/actuator/metrics";
            String response = HttpRequest.get(url)
                    .timeout(5000)
                    .execute()
                    .body();
            Map<String, Object> metrics = JSONUtil.toBean(response, Map.class);
            return R.ok(metrics);
        } catch (Exception e) {
            log.error("获取服务指标失败: {}", e.getMessage());
            return R.fail("获取服务指标失败: " + e.getMessage());
        }
    }

    /**
     * 获取服务健康检查详情
     */
    @Operation(summary = "获取服务健康检查详情")
    @GetMapping("/health-detail/{serviceName}")
    public R<Map<String, Object>> getHealthDetail(
            @PathVariable String serviceName,
            @RequestParam(defaultValue = "8080") Integer port) {
        try {
            String url = "http://" + serviceName + ":" + port + "/actuator/health";
            String response = HttpRequest.get(url)
                    .timeout(5000)
                    .execute()
                    .body();
            Map<String, Object> health = JSONUtil.toBean(response, Map.class);
            return R.ok(health);
        } catch (Exception e) {
            log.error("获取健康检查详情失败: {}", e.getMessage());
            return R.fail("获取健康检查详情失败: " + e.getMessage());
        }
    }

}
