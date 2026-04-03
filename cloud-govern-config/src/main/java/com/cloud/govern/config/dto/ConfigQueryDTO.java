package com.cloud.govern.config.dto;

import lombok.Data;

/**
 * 配置查询 DTO
 */
@Data
public class ConfigQueryDTO {
    private String dataId;
    private String group;
    private String tenant;
    private Integer pageNo = 1;
    private Integer pageSize = 10;
}
