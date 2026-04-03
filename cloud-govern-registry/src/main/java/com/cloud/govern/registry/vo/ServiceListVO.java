package com.cloud.govern.registry.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 服务列表 VO
 *
 * @author cloud-govern
 */
@Data
@Schema(description = "服务列表")
public class ServiceListVO {

    @Schema(description = "总数")
    private Integer count;

    @Schema(description = "服务列表")
    private List<ServiceVO> services;

    public void setCount(Integer count) { this.count = count; }
    public void setServices(List<ServiceVO> services) { this.services = services; }
}
