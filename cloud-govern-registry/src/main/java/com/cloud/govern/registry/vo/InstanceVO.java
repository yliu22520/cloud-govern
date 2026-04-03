package com.cloud.govern.registry.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Map;

/**
 * 实例 VO
 *
 * @author cloud-govern
 */
@Data
@Schema(description = "实例信息")
public class InstanceVO {

    @Schema(description = "实例ID")
    private String instanceId;

    @Schema(description = "实例IP")
    private String ip;

    @Schema(description = "实例端口")
    private Integer port;

    @Schema(description = "权重")
    private Double weight;

    @Schema(description = "是否健康")
    private Boolean healthy;

    @Schema(description = "是否启用")
    private Boolean enabled;

    @Schema(description = "是否标记")
    private Boolean marked;

    @Schema(description = "集群名")
    private String clusterName;

    @Schema(description = "服务名")
    private String serviceName;

    @Schema(description = "元数据")
    private Map<String, String> metadata;
    public void setInstanceId(String instanceId) { this.instanceId = instanceId; }
    public void setIp(String ip) { this.ip = ip; }
    public void setPort(Integer port) { this.port = port; }
    public void setWeight(Double weight) { this.weight = weight; }
    public void setHealthy(Boolean healthy) { this.healthy = healthy; }
    public void setEnabled(Boolean enabled) { this.enabled = enabled; }
    public void setMarked(Boolean marked) { this.marked = marked; }
    public void setClusterName(String clusterName) { this.clusterName = clusterName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }
    public void setLastBeat(Long lastBeat) { this.lastBeat = lastBeat; }
    public void setRegisterTime(Long registerTime) { this.registerTime = registerTime; }
    public void setMetadata(Map<String,String> metadata) { this.metadata = metadata; }

    @Schema(description = "心跳时间")
    private Long lastBeat;

    @Schema(description = "注册时间")
    private Long registerTime;

}
