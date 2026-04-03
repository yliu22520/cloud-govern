package com.cloud.govern.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

/**
 * 审计日志查询 DTO
 *
 * @author cloud-govern
 */
@Data
@Schema(description = "审计日志查询")
public class AuditLogQueryDTO {

    @Schema(description = "页码")
    private Integer pageNum = 1;

    @Schema(description = "每页大小")
    private Integer pageSize = 10;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "操作描述")
    private String operation;

    @Schema(description = "操作状态：1成功 0失败")
    private Integer status;

    @Schema(description = "开始时间")
    private Date startTime;

    @Schema(description = "结束时间")
    private Date endTime;

}
