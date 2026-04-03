package com.cloud.govern.monitor.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 告警记录实体
 *
 * @author cloud-govern
 */
@Data
@TableName("sys_alert_record")
@Schema(description = "告警记录")
public class SysAlertRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId
    @Schema(description = "记录ID")
    private Long id;

    @Schema(description = "规则ID")
    private Long ruleId;

    @Schema(description = "规则名称")
    private String ruleName;

    @Schema(description = "服务名称")
    private String serviceName;

    @Schema(description = "告警类型")
    private String alertType;

    @Schema(description = "告警级别")
    private String severity;

    @Schema(description = "告警消息")
    private String message;

    @Schema(description = "通知状态：PENDING/SENT/FAILED")
    private String status;

    @Schema(description = "错误信息")
    private String errorMsg;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "通知时间")
    private Date notifyTime;

}
