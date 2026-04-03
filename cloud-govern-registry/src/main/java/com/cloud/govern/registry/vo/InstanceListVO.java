package com.cloud.govern.registry.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 实例列表 VO
 *
 * @author cloud-govern
 */
@Data
@Schema(description = "实例列表")
public class InstanceListVO {

    @Schema(description = "服务名")
    private String name;

    @Schema(description = "分组名")
    private String groupName;

    @Schema(description = "集群")
    private String clusters;

    @Schema(description = "缓存毫秒")
    private Long cacheMillis;

    @Schema(description = "实例列表")
    private List<InstanceVO> hosts;

    @Schema(description = "校验和")
    private String checksum;

    @Schema(description = "上次刷新时间")
    private Long lastRefTime;

    public void setName(String name) { this.name = name; }
    public void setGroupName(String groupName) { this.groupName = groupName; }
    public void setClusters(String clusters) { this.clusters = clusters; }
    public void setCacheMillis(Long cacheMillis) { this.cacheMillis = cacheMillis; }
    public void setChecksum(String checksum) { this.checksum = checksum; }
    public void setLastRefTime(Long lastRefTime) { this.lastRefTime = lastRefTime; }

}
