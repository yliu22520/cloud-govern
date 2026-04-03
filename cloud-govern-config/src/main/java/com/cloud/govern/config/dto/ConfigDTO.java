package com.cloud.govern.config.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * 配置 DTO
 */
@Data
public class ConfigDTO {
    @NotBlank(message = "Data ID不能为空")
    private String dataId;

    @NotBlank(message = "Group不能为空")
    private String group;

    private String tenant;

    @NotBlank(message = "配置内容不能为空")
    private String content;

    private String type;
}
