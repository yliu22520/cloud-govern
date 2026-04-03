package com.cloud.govern.system.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 审计日志实体
 *
 * @author cloud-govern
 */
@Data
@TableName("sys_audit_log")
@Schema(description = "审计日志")
public class SysAuditLog implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId
    @Schema(description = "日志ID")
    private Long id;

    @Schema(description = "操作用户ID")
    private Long userId;

    @Schema(description = "操作用户名")
    private String username;

    @Schema(description = "操作描述")
    private String operation;

    @Schema(description = "请求方法")
    private String method;

    @Schema(description = "请求参数")
    private String params;

    @Schema(description = "IP地址")
    private String ip;

    @Schema(description = "操作结果")
    private String result;

    @Schema(description = "操作状态：1成功 0失败")
    private Integer status;

    @Schema(description = "错误信息")
    private String errorMsg;

    @Schema(description = "执行时长(ms)")
    private Long duration;

    @Schema(description = "创建时间")
    private Date createTime;

}
