package com.cloud.govern.monitor.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 告警规则实体
 *
 * @author cloud-govern
 */
@Data
@TableName("sys_alert_rule")
@Schema(description = "告警规则")
public class SysAlertRule implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId
    @Schema(description = "规则ID")
    private Long id;

    @Schema(description = "规则名称")
    private String ruleName;

    @Schema(description = "服务名称")
    private String serviceName;

    @Schema(description = "告警类型：HEALTH/MEMORY/CPU")
    private String alertType;

    @Schema(description = "告警条件(JSON)")
    private String condition;

    @Schema(description = "告警级别：INFO/WARNING/ERROR/CRITICAL")
    private String severity;

    @Schema(description = "通知方式：EMAIL/SMS/WEBHOOK")
    private String notifyType;

    @Schema(description = "通知配置(JSON)")
    private String notifyConfig;

    @Schema(description = "状态：0禁用 1启用")
    private Integer status;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "更新时间")
    private Date updateTime;

}
