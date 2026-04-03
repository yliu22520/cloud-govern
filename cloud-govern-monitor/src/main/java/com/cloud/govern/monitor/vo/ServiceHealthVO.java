package com.cloud.govern.monitor.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 服务健康状态 VO
 *
 * @author cloud-govern
 */
@Data
@Schema(description = "服务健康状态")
public class ServiceHealthVO {

    @Schema(description = "服务名称")
    private String serviceName;

    @Schema(description = "服务状态：UP/DOWN")
    private String status;

    @Schema(description = "总实例数")
    private Integer totalInstances;

    @Schema(description = "健康实例数")
    private Integer healthyInstances;

    @Schema(description = "健康率")
    private Double healthRate;

    public void setHealthRate() {
        if (totalInstances != null && totalInstances > 0 && healthyInstances != null) {
            this.healthRate = (double) healthyInstances / totalInstances * 100;
        } else {
            this.healthRate = 0.0;
        }
    }

}
