package com.cloud.govern.registry.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 服务 VO
 *
 * @author cloud-govern
 */
@Data
@Schema(description = "服务信息")
public class ServiceVO {

    @Schema(description = "服务名")
    private String name;

    @Schema(description = "分组名")
    private String groupName;

    @Schema(description = "集群数量")
    private Integer clusterCount;

    @Schema(description = "健康实例数")
    private Integer healthyInstanceCount;

    @Schema(description = "总实例数")
    private Integer totalInstanceCount;

    @Schema(description = "触发保护阈值")
    private Boolean triggerProtectThreshold;

    @Schema(description = "保护阈值")
    private Double protectThreshold;

    @Schema(description = "元数据")
    private String metadata;

    public void setMetadata(String metadata) { this.metadata = metadata; }

}
