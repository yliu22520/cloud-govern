package com.cloud.govern.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 网关路由 VO
 *
 * @author cloud-govern
 */
@Data
@Schema(description = "网关路由信息")
public class GatewayRouteVO {

    @Schema(description = "路由ID")
    private String id;

    @Schema(description = "路由名称")
    private String routeName;

    @Schema(description = "路由URI")
    private String uri;

    @Schema(description = "谓词配置")
    private List<PredicateVO> predicates;

    @Schema(description = "过滤器配置")
    private List<FilterVO> filters;

    @Schema(description = "元数据")
    private Map<String, Object> metadata;

    @Schema(description = "排序")
    private Integer sortOrder;

    @Schema(description = "状态：0禁用 1启用")
    private Integer status;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "更新时间")
    private Date updateTime;

    @Data
    @Schema(description = "谓词配置")
    public static class PredicateVO {
        @Schema(description = "谓词名称")
        private String name;
        @Schema(description = "谓词参数")
        private Map<String, String> args;
    }

    @Data
    @Schema(description = "过滤器配置")
    public static class FilterVO {
        @Schema(description = "过滤器名称")
        private String name;
        @Schema(description = "过滤器参数")
        private Map<String, String> args;
    }

}
