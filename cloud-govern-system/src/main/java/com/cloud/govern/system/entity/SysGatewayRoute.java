package com.cloud.govern.system.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 网关路由实体
 *
 * @author cloud-govern
 */
@Data
@TableName("sys_gateway_route")
@Schema(description = "网关路由")
public class SysGatewayRoute implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId
    @Schema(description = "路由ID")
    private String id;

    @Schema(description = "路由名称")
    private String routeName;

    @Schema(description = "路由URI")
    private String uri;

    @Schema(description = "谓词配置(JSON)")
    private String predicates;

    @Schema(description = "过滤器配置(JSON)")
    private String filters;

    @Schema(description = "元数据(JSON)")
    private String metadata;

    @Schema(description = "排序")
    private Integer sortOrder;

    @Schema(description = "状态：0禁用 1启用")
    private Integer status;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "更新时间")
    private Date updateTime;

}
