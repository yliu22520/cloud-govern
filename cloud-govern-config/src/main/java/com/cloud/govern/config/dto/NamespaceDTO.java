package com.cloud.govern.config.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * 命名空间 DTO
 */
@Data
public class NamespaceDTO {
    @NotBlank(message = "命名空间ID不能为空")
    private String namespaceId;

    @NotBlank(message = "命名空间名称不能为空")
    private String namespaceName;

    private String namespaceDesc;
}
