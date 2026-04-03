package com.cloud.govern.registry.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 实例更新 DTO
 *
 * @author cloud-govern
 */
@Data
@Schema(description = "实例更新参数")
public class InstanceUpdateDTO {

    @Schema(description = "服务名", required = true)
    private String serviceName;

    @Schema(description = "分组名", example = "DEFAULT_GROUP")
    private String groupName = "DEFAULT_GROUP";

    @Schema(description = "实例IP", required = true)
    private String ip;

    @Schema(description = "实例端口", required = true)
    private Integer port;

    @Schema(description = "集群名")
    private String clusterName;

    @Schema(description = "权重 (0.01-10000)")
    private Double weight;

    @Schema(description = "是否启用")
    private Boolean enabled;

    @Schema(description = "元数据 (JSON格式)")
    private String metadata;

}
