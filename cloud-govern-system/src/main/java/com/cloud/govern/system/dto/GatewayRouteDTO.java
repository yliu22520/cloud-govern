package com.cloud.govern.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 网关路由 DTO
 *
 * @author cloud-govern
 */
@Data
@Schema(description = "网关路由信息")
public class GatewayRouteDTO {

    @Schema(description = "路由ID")
    private String id;

    @NotBlank(message = "路由名称不能为空")
    @Schema(description = "路由名称")
    private String routeName;

    @NotBlank(message = "路由URI不能为空")
    @Schema(description = "路由URI，如：lb://cloud-govern-system")
    private String uri;

    @Schema(description = "谓词配置")
    private List<PredicateDTO> predicates;

    @Schema(description = "过滤器配置")
    private List<FilterDTO> filters;

    @Schema(description = "元数据")
    private Map<String, Object> metadata;

    @Schema(description = "排序")
    private Integer sortOrder = 0;

    @Schema(description = "状态：0禁用 1启用")
    private Integer status = 1;

    @Data
    @Schema(description = "谓词配置")
    public static class PredicateDTO {
        @Schema(description = "谓词名称，如：Path")
        private String name;
        @Schema(description = "谓词参数")
        private Map<String, String> args;
    }

    @Data
    @Schema(description = "过滤器配置")
    public static class FilterDTO {
        @Schema(description = "过滤器名称，如：StripPrefix")
        private String name;
        @Schema(description = "过滤器参数")
        private Map<String, String> args;
    }

}
